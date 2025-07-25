package ru.orders.exchange.exchange.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.orders.exchange.exchange.exception.UserNotFoundException;
import ru.orders.exchange.exchange.keyboard.BackSingleKeyBoard;
import ru.orders.exchange.exchange.keyboard.MainKeyBoard;
import ru.orders.exchange.exchange.model.State;
import ru.orders.exchange.exchange.model.User;
import ru.orders.exchange.exchange.repository.UserRepository;
import ru.orders.exchange.exchange.storage.StatesStorage;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@RequiredArgsConstructor
@Component(StatesService.REVIEW)
public class ReviewService implements StatesService {
    private final StatesStorage statesStorage;
    private final Set<Long> reviewStates = ConcurrentHashMap.newKeySet();
    private final MessageUtils messageUtils;
    private final UserRepository userRepository;

    @Override
    public void doWork(Message message) {
        if (!reviewStates.contains(message.getChatId())) {
            reviewStates.add(message.getChatId());
            messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Напишите все что хотите", BackSingleKeyBoard.getReplyKeyBoard());
            return;
        } else {
            continueQuestionnaire(message);
        }
    }

    public void continueQuestionnaire(Message message) {
        if (!message.hasText()) {
            messageUtils.sendMessage(message.getChatId(), "Недопустимое сообщение, напишите текст отзыва");
            return;
        }
        User userFrom = userRepository.findById(message.getChatId()).orElseThrow(() -> new UserNotFoundException(message.getChatId()));
        List<User> users = userRepository.findAll();
        messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Спасибо за ваш отзыв!", MainKeyBoard.getReplyKeyBoard());
        for (User user : users) {
            if (!Objects.equals(user.getChatId(), message.getChatId())) {
                messageUtils.sendMessageWithKeyboardDown(user.getChatId(), "Отзыв от " + userFrom.getUsername() + ":\n" + message.getText(), MainKeyBoard.getReplyKeyBoard());
            }
        }
        reviewStates.remove(message.getChatId());
        statesStorage.setState(message.getChatId(), State.MAIN_MENU);
    }

}
