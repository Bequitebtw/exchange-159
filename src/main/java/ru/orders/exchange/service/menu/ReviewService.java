package ru.orders.exchange.service.menu;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.orders.exchange.buttons.Button;
import ru.orders.exchange.buttons.Hint;
import ru.orders.exchange.keyboard.HomeSingleKeyboard;
import ru.orders.exchange.keyboard.MainKeyboard;
import ru.orders.exchange.model.User;
import ru.orders.exchange.sender.MessageSender;
import ru.orders.exchange.storage.cache.UserStorage;
import ru.orders.exchange.storage.menu.MainStateStorage;
import ru.orders.exchange.storage.menu.ReviewStateStorage;
import ru.orders.exchange.transactional.UserTransactionalService;

import java.util.List;
import java.util.Objects;

@RequiredArgsConstructor
@Component(StateService.REVIEW)
public class ReviewService implements StateService {
    private final MainStateStorage mainStateStorage;
    private final ReviewStateStorage reviewStateStorage;
    private final MessageSender messageUtils;
    private final UserTransactionalService userTransactionalService;
    private final UserStorage userStorage;
    private final static List<Long> reviewChatIds = List.of(786439441L, 804555908L); // Example chat IDs for review

    @Override
    public void doWork(Message message) {
        Long chatId = message.getChatId();
        if (!reviewStateStorage.contains(chatId)) {
            reviewStateStorage.add(chatId);
            messageUtils.sendMessageWithKeyboardDown(chatId, "Ваши отзывы и предложения", HomeSingleKeyboard.getReplyKeyBoard());
        } else {
            continueQuestionnaire(message);
        }
    }

    public void continueQuestionnaire(Message message) {
        Long chatId = message.getChatId();
        if (!message.hasText()) {
            messageUtils.sendMessageWithKeyboardDown(chatId, "Недопустимое сообщение, напишите текст отзыва", HomeSingleKeyboard.getReplyKeyBoard());
            return;
        }
        if (message.getText().equals(Button.home) || message.getText().equals(Button.review)) {
            return;
        }
        User userFrom = new User();
        if (userStorage.contains(message.getChatId())) {
            userFrom = userStorage.get(message.getChatId());
        } else {
            userFrom = userTransactionalService.findById(message.getChatId());
        }

//        List<User> users = userTransactionalService.findAll();
        messageUtils.sendMessage(chatId, "Спасибо за ваш отзыв! \uD83D\uDC6E\uD83C\uDFFC\u200D♀\uFE0F");
        messageUtils.sendMessageWithKeyboardDown(chatId, Hint.profileHint, MainKeyboard.getReplyKeyBoard());
        for (Long id : reviewChatIds) {
            if (!Objects.equals(id, chatId)) {
                messageUtils.sendMessageWithKeyboardDown(id, "Отзыв от @" + userFrom.getUsername() + ":\n" + message.getText(), MainKeyboard.getReplyKeyBoard());
            }
        }

        reviewStateStorage.remove(chatId);
        mainStateStorage.remove(chatId);
    }
}
