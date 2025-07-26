package ru.orders.exchange.service.profile;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendAnimation;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.orders.exchange.exception.UserNotFoundException;
import ru.orders.exchange.keyboard.MainKeyBoard;
import ru.orders.exchange.keyboard.SingleKeyboard;
import ru.orders.exchange.model.State;
import ru.orders.exchange.model.User;
import ru.orders.exchange.repository.UserRepository;
import ru.orders.exchange.sender.ProfileSender;
import ru.orders.exchange.utils.MessageUtils;
import ru.orders.exchange.states.ProfileState;
import ru.orders.exchange.storage.ProfileStateStorage;
import ru.orders.exchange.storage.state.MainStateStorage;
import ru.orders.exchange.storage.cache.UserStorage;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class ReFillProfileService {
    private static final String START_PROFILE_MESSAGE = "Давай перезаполним твой профиль!";
    private static final String NAME_PROMPT = "Как вас зовут?";
    private static final String DESCRIPTION_PROMPT = "Расскажите немного о себе!";
    private static final String YEARS_PROMPT = "Сколько вам лет?";
    private static final String CITY_PROMPT = "В каком городе вы проживаете?";
    private static final String INVALID_FORMAT_MESSAGE = "Неверный формат сообщения";
    private static final String INVALID_COMMAND_MESSAGE = "Я тебя не понимаю, попробуй еще раз";
    private static final String PROFILE_UPDATED_MESSAGE = "Вы успешно обновили свой профиль!";
    private static final String PROFILE_GIF_URL = "https://media0.giphy.com/media/v1.Y2lkPTc5MGI3NjExcnBuZDQxMTZzYzB5NWFqa2liNGFxMHV2c29jbGxkenlseHlqYXViMiZlcD12MV9pbnRlcm5hbF9naWZfYnlfaWQmY3Q9Zw/ReycznqpTfwuwefOl4/giphy.gif";

    private final UserRepository userRepository;
    private final MessageUtils messageUtils;
    private final MainStateStorage mainStateStorage;
    private final UserStorage userStorage;
    private final ProfileSender profileSender;
    private final ProfileStateStorage profileStateStorage;
    private final Map<Long, Pair<User, RefillStep>> steps = new ConcurrentHashMap<>();

    public void updateProfile(Message message) {
        if (!steps.containsKey(message.getChatId())) {
            initializeProfileUpdate(message.getChatId());
        } else if (isValidMessage(message)) {
            processProfileUpdate(message);
        }
    }

    private void initializeProfileUpdate(Long chatId) {
        User user = userRepository.findById(chatId)
                .orElseThrow(() -> new UserNotFoundException(chatId));
        steps.put(chatId, Pair.of(user, RefillStep.NAME));

        SendAnimation sendAnimation = SendAnimation.builder()
                .chatId(chatId)
                .animation(new InputFile(PROFILE_GIF_URL))
                .caption(START_PROFILE_MESSAGE)
                .build();
        messageUtils.sendGif(sendAnimation);
        messageUtils.sendMessageWithKeyboardDown(chatId, NAME_PROMPT,
                new SingleKeyboard(user.getUsername()).getReplyKeyBoard());
    }

    private boolean isValidMessage(Message message) {
        if (!message.hasText()) {
            messageUtils.sendMessage(message.getChatId(), INVALID_FORMAT_MESSAGE);
            return false;
        }
        if (message.getText().startsWith("/")) {
            messageUtils.sendMessage(message.getChatId(), INVALID_COMMAND_MESSAGE);
            return false;
        }
        return true;
    }

    private void processProfileUpdate(Message message) {
        Long chatId = message.getChatId();
        Pair<User, RefillStep> userStepPair = steps.get(chatId);
        User user = userStepPair.getLeft();
        RefillStep step = userStepPair.getRight();

        switch (step) {
            case NAME -> updateName(message, user, chatId);
            case DESCRIPTION -> updateDescription(message, user, chatId);
            case YEARS -> updateYears(message, user, chatId);
            case CITY -> completeProfileUpdate(message, user, chatId);
        }
    }

    private void updateName(Message message, User user, Long chatId) {
        user.setUsername(message.getText());
        steps.put(chatId, Pair.of(user, RefillStep.DESCRIPTION));
        messageUtils.sendMessageWithKeyboardDown(chatId, DESCRIPTION_PROMPT,
                new SingleKeyboard(user.getDescription()).getReplyKeyBoard());
    }

    private void updateDescription(Message message, User user, Long chatId) {
        user.setDescription(message.getText());
        steps.put(chatId, Pair.of(user, RefillStep.YEARS));
        messageUtils.sendMessageWithKeyboardDown(chatId, YEARS_PROMPT,
                new SingleKeyboard(user.getYears().toString()).getReplyKeyBoard());
    }

    private void updateYears(Message message, User user, Long chatId) {
        try {
            Integer years = Integer.parseInt(message.getText());
            user.setYears(years);
            steps.put(chatId, Pair.of(user, RefillStep.CITY));
            messageUtils.sendMessageWithKeyboardDown(chatId, CITY_PROMPT,
                    new SingleKeyboard(user.getCity()).getReplyKeyBoard());
        } catch (NumberFormatException e) {
            messageUtils.sendMessage(chatId, INVALID_FORMAT_MESSAGE);
        }
    }

    private void completeProfileUpdate(Message message, User user, Long chatId) {
        user.setCity(message.getText());
        userRepository.save(user);
        profileStateStorage.setState(message.getChatId(), ProfileState.PROFILE);
        mainStateStorage.save(chatId, State.PROFILE);

        steps.remove(chatId);
        userStorage.save(chatId, user);
        messageUtils.sendMessageWithKeyboardDown(chatId, PROFILE_UPDATED_MESSAGE,
                MainKeyBoard.getReplyKeyBoard());
        profileSender.sendProfile(message);
    }

    public enum RefillStep {
        NAME,
        DESCRIPTION,
        YEARS,
        CITY
    }
}