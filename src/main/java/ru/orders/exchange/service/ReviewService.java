package ru.orders.exchange.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.orders.exchange.exception.UserNotFoundException;
import ru.orders.exchange.keyboard.BackSingleKeyBoard;
import ru.orders.exchange.keyboard.MainKeyBoard;
import ru.orders.exchange.model.User;
import ru.orders.exchange.repository.UserRepository;
import ru.orders.exchange.storage.state.MainStateStorage;
import ru.orders.exchange.storage.state.ReviewStateStorage;
import ru.orders.exchange.utils.MessageUtils;

import java.util.List;
import java.util.Objects;

@RequiredArgsConstructor
@Component(StateService.REVIEW)
public class ReviewService implements StateService {
    private final MainStateStorage mainStateStorage;
    private final ReviewStateStorage reviewStateStorage;
    private final MessageUtils messageUtils;
    private final UserRepository userRepository;

    @Override
    public void doWork(Message message) {
        Long chatId = message.getChatId();
        if (!reviewStateStorage.contains(chatId)) {
            reviewStateStorage.add(chatId);
            messageUtils.sendMessageWithKeyboardDown(chatId, "Напишите все что хотите", BackSingleKeyBoard.getReplyKeyBoard());
        } else {
            continueQuestionnaire(message);
        }
    }

    public void continueQuestionnaire(Message message) {
        Long chatId = message.getChatId();
        if (!message.hasText()) {
            messageUtils.sendMessage(chatId, "Недопустимое сообщение, напишите текст отзыва");
            return;
        }

        User userFrom = userRepository.findById(chatId)
                .orElseThrow(() -> new UserNotFoundException(chatId));

        List<User> users = userRepository.findAll();

        messageUtils.sendMessageWithKeyboardDown(chatId, "Спасибо за ваш отзыв!", MainKeyBoard.getReplyKeyBoard());

        for (User user : users) {
            if (!Objects.equals(user.getChatId(), chatId)) {
                messageUtils.sendMessageWithKeyboardDown(user.getChatId(), "Отзыв от " + userFrom.getUsername() + ":\n" + message.getText(), MainKeyBoard.getReplyKeyBoard());
            }
        }

        reviewStateStorage.remove(chatId);
        mainStateStorage.clear(chatId);
    }
}
