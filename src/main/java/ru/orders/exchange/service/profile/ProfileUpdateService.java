package ru.orders.exchange.service.profile;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendAnimation;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.orders.exchange.keyboard.LocationUpdateKeyboard;
import ru.orders.exchange.keyboard.MainKeyboard;
import ru.orders.exchange.keyboard.SingleKeyboard;
import ru.orders.exchange.model.User;
import ru.orders.exchange.sender.MessageSender;
import ru.orders.exchange.sender.ProfileSender;
import ru.orders.exchange.states.MainState;
import ru.orders.exchange.states.ProfileState;
import ru.orders.exchange.steps.ProfileUpdateStep;
import ru.orders.exchange.storage.cache.UserStorage;
import ru.orders.exchange.storage.menu.MainStateStorage;
import ru.orders.exchange.storage.menu.ProfileStateStorage;
import ru.orders.exchange.storage.profile.ProfileUpdateStepStorage;
import ru.orders.exchange.transactional.UserTransactionalService;
import ru.orders.exchange.utils.LocationUtils;
import ru.orders.exchange.utils.MessageValidator;

import java.io.IOException;

import static ru.orders.exchange.steps.ProfileUpdateStep.*;

@Service
@RequiredArgsConstructor
public class ProfileUpdateService {
    private static final String START_PROFILE_MESSAGE = "Давай перезаполним твой профиль!";
    private static final String INVALID_FORMAT_MESSAGE = "Неверный формат сообщения";
    private static final String INVALID_COMMAND_MESSAGE = "Я тебя не понимаю, попробуй еще раз";
    private static final String PROFILE_UPDATED_MESSAGE = "Вы успешно обновили свой профиль!";
    private static final String PROFILE_GIF_URL = "https://media0.giphy.com/media/v1.Y2lkPTc5MGI3NjExcnBuZDQxMTZzYzB5NWFqa2liNGFxMHV2c29jbGxkenlseHlqYXViMiZlcD12MV9pbnRlcm5hbF9naWZfYnlfaWQmY3Q9Zw/ReycznqpTfwuwefOl4/giphy.gif";
    private final UserTransactionalService userTransactionalService;
    private final MessageSender messageUtils;
    private final MainStateStorage mainStateStorage;
    private final UserStorage userStorage;
    private final ProfileSender profileSender;
    private final ProfileStateStorage profileStateStorage;
    private final ProfileUpdateStepStorage profileUpdateStepStorage;
    private final MessageValidator messageValidator;
    private final LocationUtils locationUtils;

    public void updateProfile(Message message) {
        if (!profileUpdateStepStorage.contains(message.getChatId())) {
            initializeProfileUpdate(message.getChatId());
        } else {
            processProfileUpdate(message);
        }
    }

    protected void initializeProfileUpdate(Long chatId) {
        User user = userTransactionalService.findById(chatId);

        profileUpdateStepStorage.save(chatId, Pair.of(user, NAME));

        SendAnimation sendAnimation = SendAnimation.builder()
                .chatId(chatId)
                .animation(new InputFile(PROFILE_GIF_URL))
                .caption(START_PROFILE_MESSAGE)
                .build();
        messageUtils.sendGif(sendAnimation);
        messageUtils.sendMessageWithKeyboardDown(chatId, NAME.getPrompt(),
                new SingleKeyboard(user.getName()).getReplyKeyBoard());
    }

    private void processProfileUpdate(Message message) {
        Long chatId = message.getChatId();
        User user = profileUpdateStepStorage.getLeft(chatId);
        ProfileUpdateStep step = profileUpdateStepStorage.getRight(chatId);

        switch (step) {
            case NAME -> updateName(message, user, chatId);
            case YEARS -> updateYears(message, user, chatId);
            case CITY -> completeProfileUpdate(message, user, chatId);
        }
    }

    private void updateName(Message message, User user, Long chatId) {
        if (messageValidator.isValidText(message)) {
            if (!messageValidator.hasNoDigits(message.getText())) {
                messageUtils.sendMessage(message.getChatId(), "Имя с цифрами? Попробуй еще раз");
                messageUtils.sendMessageWithKeyboardDown(chatId, NAME.getPrompt(),
                        new SingleKeyboard(user.getName()).getReplyKeyBoard());
                return;
            }
            user.setName(message.getText());
            profileUpdateStepStorage.save(chatId, Pair.of(user, ProfileUpdateStep.YEARS));
            messageUtils.sendMessageWithKeyboardDown(chatId, ProfileUpdateStep.YEARS.getPrompt(),
                    new SingleKeyboard(user.getYears().toString()).getReplyKeyBoard());
            return;
        }
        messageUtils.sendMessage(chatId, INVALID_FORMAT_MESSAGE);
        messageUtils.sendMessageWithKeyboardDown(chatId, NAME.getPrompt(),
                new SingleKeyboard(user.getName()).getReplyKeyBoard());
    }

    private void updateYears(Message message, User user, Long chatId) {
        if (messageValidator.isValidText(message)) {
            if (!messageValidator.hasNoDigits(message.getText())) {
                int years;
                try {
                    years = Integer.parseInt(message.getText());
                } catch (NumberFormatException e) {
                    messageUtils.sendMessage(message.getChatId(), "Возраст с буквами? Попробуй еще раз");
                    messageUtils.sendMessageWithKeyboardDown(chatId, YEARS.getPrompt(),
                            new SingleKeyboard(user.getName()).getReplyKeyBoard());
                    return;
                }
                if (years > 80) {
                    messageUtils.sendMessage(message.getChatId(), "Ты что, дедушка? Введи реальный возраст");
                    messageUtils.sendMessageWithKeyboardDown(chatId, YEARS.getPrompt(),
                            new SingleKeyboard(user.getName()).getReplyKeyBoard());
                    return;
                }
                if (years < 10) {
                    messageUtils.sendMessage(message.getChatId(), "Ты что, малолетка? Иди обратно в тик ток)))");
                    messageUtils.sendMessageWithKeyboardDown(chatId, YEARS.getPrompt(),
                            new SingleKeyboard(user.getName()).getReplyKeyBoard());
                    return;
                }
                user.setYears(years);
                profileUpdateStepStorage.save(chatId, Pair.of(user, ProfileUpdateStep.CITY));
                messageUtils.sendMessageWithKeyboardDown(chatId, CITY.getPrompt(),
                        new LocationUpdateKeyboard(user.getCity()).getReplyKeyBoard());
                return;
            }
            messageUtils.sendMessage(chatId, "Неверный формат сообщения");
            messageUtils.sendMessageWithKeyboardDown(chatId, YEARS.getPrompt(),
                    new SingleKeyboard(user.getName()).getReplyKeyBoard());
        } else {
            messageUtils.sendMessage(chatId, "Неверный формат сообщения");
            messageUtils.sendMessageWithKeyboardDown(chatId, YEARS.getPrompt(),
                    new SingleKeyboard(user.getName()).getReplyKeyBoard());
        }

    }

    protected void completeProfileUpdate(Message message, User user, Long chatId) {
        if (message.hasLocation()) {
            Double lat = message.getLocation().getLatitude();
            Double lon = message.getLocation().getLongitude();
            try {
                String cityName = locationUtils.getPlaceNameInRussian(lat, lon);
                saveProfile(message, cityName, user);
            } catch (IOException | InterruptedException e) {
                messageUtils.sendMessage(chatId, "Не удалось определить местоположение, попробуй еще раз или напиши сам)");
                messageUtils.sendMessageWithKeyboardDown(chatId, CITY.getPrompt(),
                        new LocationUpdateKeyboard(user.getCity()).getReplyKeyBoard());
            }
        } else if (messageValidator.isValidText(message)) {
            saveProfile(message, message.getText(), user);
        } else {
            messageUtils.sendMessage(chatId, "Не удалось определить местоположение, попробуй еще раз или напиши сам)");
            messageUtils.sendMessageWithKeyboardDown(chatId, CITY.getPrompt(),
                    new LocationUpdateKeyboard(user.getCity()).getReplyKeyBoard());
        }

    }

    private void saveProfile(Message message, String city, User user) {
        Long chatId = message.getChatId();
        user.setCity(city);
        userTransactionalService.save(user);
        profileStateStorage.save(message.getChatId(), ProfileState.PROFILE);
        mainStateStorage.save(chatId, MainState.PROFILE);

        profileUpdateStepStorage.remove(chatId);
        userStorage.save(chatId, user);
        messageUtils.sendMessageWithKeyboardDown(chatId, PROFILE_UPDATED_MESSAGE,
                MainKeyboard.getReplyKeyBoard());
        profileSender.sendProfile(message);
    }
}