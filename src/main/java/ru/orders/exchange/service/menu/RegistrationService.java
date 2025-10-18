package ru.orders.exchange.service.menu;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendAnimation;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.orders.exchange.keyboard.LocationKeyboard;
import ru.orders.exchange.keyboard.MainKeyboard;
import ru.orders.exchange.model.User;
import ru.orders.exchange.sender.MessageSender;
import ru.orders.exchange.sender.ProfileSender;
import ru.orders.exchange.steps.RegisterStep;
import ru.orders.exchange.storage.cache.UserStorage;
import ru.orders.exchange.storage.menu.MainStateStorage;
import ru.orders.exchange.storage.menu.RegisterStepStorage;
import ru.orders.exchange.transactional.UserTransactionalService;
import ru.orders.exchange.utils.LocationUtils;
import ru.orders.exchange.utils.MessageValidator;

import java.io.IOException;
import java.util.List;


@Service(StateService.REGISTER)
@RequiredArgsConstructor
public class RegistrationService implements StateService {
    private static final String WELCOME_GIF_URL = "https://media0.giphy.com/media/v1.Y2lkPTc5MGI3NjExcnBuZDQxMTZzYzB5NWFqa2liNGFxMHV2c29jbGxkenlseHlqYXViMiZlcD12MV9pbnRlcm5hbF9naWZfYnlfaWQmY3Q9Zw/ReycznqpTfwuwefOl4/giphy.gif";
    //Хранилище шагов регистрации
    private final RegisterStepStorage registerStepStorage;
    //Хранилище главного состояние меню
    private final MainStateStorage mainStateStorage;
    private final UserTransactionalService userTransactionalService;
    private final MessageSender messageUtils;
    private final UserStorage userStorage;
    private final ProfileSender profileSender;
    private final MenuService menuService;
    private final MessageValidator messageValidator;
    private final LocationUtils locationUtils;
    private final static List<Long> reviewChatIds = List.of(786439441L, 804555908L); // Example chat IDs for register

    @Override
    public void doWork(Message message) {

        Long chatId = message.getChatId();
        if (!registerStepStorage.contains(chatId)) {
            initializeRegistration(message);
        } else {
            processStep(message);
        }
    }

    private void initializeRegistration(Message message) {
        Long chatId = message.getChatId();
        User user = new User();
        user.setChatId(chatId);
        user.setUsername(message.getFrom().getUserName());

        registerStepStorage.save(chatId, Pair.of(user, RegisterStep.NAME));

        SendAnimation sendAnimation = SendAnimation.builder()
                .chatId(chatId)
                .animation(new InputFile(WELCOME_GIF_URL))
                .caption("Давай заполним твой профиль!")
                .build();
        messageUtils.sendGif(sendAnimation);
        promptNextStep(message, RegisterStep.NAME);
    }

    private void processStep(Message message) {
        Long chatId = message.getChatId();
        User user = registerStepStorage.getLeft(chatId);
        RegisterStep step = registerStepStorage.getRight(chatId);
        switch (step) {
            case NAME -> {

                if (messageValidator.isValidText(message)) {
                    if (!messageValidator.hasNoDigits(message.getText())) {
                        sendErrorMessage(message.getChatId(), "Имя с цифрами? Попробуй еще раз");
                        promptNextStep(message, step);
                        return;
                    }
                    if (message.getText().length() >= 2 && message.getText().length() <= 12) {
                        user.setName(message.getText());
                        promptNextStep(message, RegisterStep.YEARS);
                        return;
                    }
                    sendErrorMessage(message.getChatId(), "Не думаю что тебя так зовут, введи настоящее имя \uD83D\uDE08");
                    promptNextStep(message, step);
                    return;
                }
                sendErrorMessage(message.getChatId(), "Ну ты и ебанат, не можешь написать свое имя ахывхахывхавы");
                promptNextStep(message, step);
            }
            case YEARS -> {
                if (messageValidator.isValidText(message)) {
                    if (!messageValidator.hasNoDigits(message.getText())) {
                        int years;
                        try {
                            years = Integer.parseInt(message.getText());
                        } catch (NumberFormatException e) {
                            sendErrorMessage(message.getChatId(), "Возраст с буквами? Попробуй еще раз");
                            promptNextStep(message, step);
                            return;
                        }
                        if (years > 80) {
                            sendErrorMessage(message.getChatId(), "Ты что, дедушка? Введи реальный возраст");
                            promptNextStep(message, step);
                            return;
                        }
                        if (years < 10) {
                            sendErrorMessage(message.getChatId(), "Ты что, малолетка? Иди обратно в тик ток)))");
                            promptNextStep(message, step);
                            return;
                        }
                        user.setYears(years);
                        promptNextStep(message, RegisterStep.CITY);
                        return;
                    }
                }
                sendErrorMessage(chatId, "Неправильный формат сообщения");
                promptNextStep(message, step);
            }
            case CITY -> {
                if (message.hasLocation()) {
                    Double lat = message.getLocation().getLatitude();
                    Double lon = message.getLocation().getLongitude();
                    try {
                        String cityName = locationUtils.getPlaceNameInRussian(lat, lon);
                        user.setCity(cityName);
                        completeRegistration(message, user);
                    } catch (IOException | InterruptedException e) {
                        sendErrorMessage(chatId, "Не удалось определить местоположение, попробуй еще раз или напиши сам)");
                        promptNextStep(message, step);
                    }
                } else if (messageValidator.isValidText(message)) {
                    if (!messageValidator.hasNoDigits(message.getText())) {
                        sendErrorMessage(message.getChatId(), "Город с цифрами? Попробуй еще раз");
                        promptNextStep(message, step);
                        return;
                    }
                    user.setCity(message.getText());
                    completeRegistration(message, user);
                } else {
                    sendErrorMessage(chatId, "Я тебя не понимаю, попробуй еще раз");
                    promptNextStep(message, step);
                }

            }
        }
    }

    private void promptNextStep(Message message, RegisterStep step) {
        if (step != null) {
            registerStepStorage.save(message.getChatId(), Pair.of(registerStepStorage.get(message.getChatId()).getLeft(), step));

            if (step.equals(RegisterStep.CITY)) {
                messageUtils.sendMessageWithKeyboardDown(message.getChatId(), step.getPrompt(), LocationKeyboard.getReplyKeyBoard());
                return;
            }
            messageUtils.sendMessage(
                    message.getChatId(),
                    step.getPrompt()
            );
        }
    }

    private void completeRegistration(Message message, User user) {
        Long chatId = message.getChatId();
        userTransactionalService.save(user);
        mainStateStorage.remove(message.getChatId());
        registerStepStorage.remove(chatId);
        userStorage.save(chatId, user);
        profileSender.sendProfile(message, MainKeyboard.getReplyKeyBoard());
        for (Long id : reviewChatIds) {
            messageUtils.sendMessage(id, String.format("Пользователь @" + user.getUsername() + " зарегистрировался!"));
        }
        messageUtils.sendMessage(
                chatId,
                "Для дальнейшего использования заполни свои вещи!"
        );
        menuService.doWork(message);
    }

    private void sendErrorMessage(Long chatId, String message) {
        messageUtils.sendMessage(
                chatId,
                message
        );
    }
}