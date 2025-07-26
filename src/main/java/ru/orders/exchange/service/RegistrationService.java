package ru.orders.exchange.service;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendAnimation;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.orders.exchange.keyboard.MainKeyBoard;
import ru.orders.exchange.model.User;
import ru.orders.exchange.repository.UserRepository;
import ru.orders.exchange.sender.ProfileSender;
import ru.orders.exchange.storage.cache.UserStorage;
import ru.orders.exchange.storage.state.MainStateStorage;
import ru.orders.exchange.utils.MessageUtils;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service(StateService.REGISTER)
@RequiredArgsConstructor
public class RegistrationService implements StateService {
    private static final String WELCOME_GIF_URL = "https://media0.giphy.com/media/v1.Y2lkPTc5MGI3NjExcnBuZDQxMTZzYzB5NWFqa2liNGFxMHV2c29jbGxkenlseHlqYXViMiZlcD12MV9pbnRlcm5hbF9naWZfYnlfaWQmY3Q9Zw/ReycznqpTfwuwefOl4/giphy.gif";
    private final Map<Long, Pair<User, RegisterStep>> steps = new ConcurrentHashMap<>();
    private final UserRepository userRepository;
    private final MessageUtils messageUtils;
    private final MainStateStorage mainStateStorage;
    private final UserStorage userStorage;
    private final ProfileSender profileSender;
    private final MenuService menuService;

    private enum RegisterStep {
        NAME("Как вас зовут?"),
        DESCRIPTION("Расскажите немного о себе!"),
        YEARS("Сколько вам лет?"),
        CITY("В каком городе вы проживаете?");

        private final String prompt;

        RegisterStep(String prompt) {
            this.prompt = prompt;
        }

        String getPrompt() {
            return prompt;
        }

        RegisterStep next() {
            return values().length > ordinal() + 1 ? values()[ordinal() + 1] : null;
        }
    }

    @Override
    public void doWork(Message message) {
        if (!message.hasText()) {
            sendErrorMessage(message.getChatId(), "Неверный формат сообщения");
            return;
        }

        Long chatId = message.getChatId();
        if (!steps.containsKey(chatId)) {
            initializeRegistration(message);
        } else {
            processStep(message);
        }
    }

    private void initializeRegistration(Message message) {
        Long chatId = message.getChatId();
        User user = new User();
        user.setChatId(chatId);
        steps.put(chatId, Pair.of(user, RegisterStep.NAME));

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
        Pair<User, RegisterStep> currentState = steps.get(chatId);
        User user = currentState.getLeft();
        RegisterStep step = currentState.getRight();
        if (message.getText().startsWith("/")) {
            sendErrorMessage(message.getChatId(), "Я тебя не понимаю, попробуй еще раз");
            promptNextStep(message, currentState.getRight());
            return;
        }
        switch (step) {

            case NAME -> {
                user.setUsername(message.getText());
                promptNextStep(message, RegisterStep.DESCRIPTION);
            }
            case DESCRIPTION -> {
                user.setDescription(message.getText());
                promptNextStep(message, RegisterStep.YEARS);
            }
            case YEARS -> {
                try {
                    int years = Integer.parseInt(message.getText());
                    user.setYears(years);
                    promptNextStep(message, RegisterStep.CITY);
                } catch (NumberFormatException e) {
                    sendErrorMessage(chatId, "Неправильный формат возраста");
                    promptNextStep(message, step);
                }
            }
            case CITY -> {
                try {
                    Integer.parseInt(message.getText());
                    sendErrorMessage(chatId, "Город должен быть текстом, попробуй еще раз");
                    promptNextStep(message, step);
                } catch (NumberFormatException e) {
                    user.setCity(message.getText());
                    completeRegistration(message, user);
                }
            }
        }
    }

    private void promptNextStep(Message message, RegisterStep step) {
        if (step != null) {
            steps.put(message.getChatId(), Pair.of(steps.get(message.getChatId()).getLeft(), step));
            messageUtils.sendMessage(
                    message.getChatId(),
                    step.getPrompt()
            );
        }
    }

    private void completeRegistration(Message message, User user) {
        Long chatId = message.getChatId();
        userRepository.save(user);
        mainStateStorage.clear(message.getChatId());
        steps.remove(chatId);
        userStorage.save(chatId, user);
        profileSender.sendProfile(message, MainKeyBoard.getReplyKeyBoard());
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