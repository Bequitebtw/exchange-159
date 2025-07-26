package ru.orders.exchange.sender;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendAnimation;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import ru.orders.exchange.keyboard.ProfileKeyBoardStart;
import ru.orders.exchange.keyboard.ProfileKeyBoardStop;
import ru.orders.exchange.model.User;
import ru.orders.exchange.repository.UserRepository;
import ru.orders.exchange.utils.MessageUtils;
import ru.orders.exchange.storage.cache.UserStorage;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
@RequiredArgsConstructor
public class ProfileSender {
    private final UserRepository userRepository;
    private final MessageUtils messageUtils;
    private final UserStorage userStorage;
    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm dd.MM.yyyy");

    public void sendProfile(Message message, ReplyKeyboardMarkup replyKeyboardMarkup) {
        User user = new User();
        if (userStorage.get(message.getChatId()) != null) {
            user = userStorage.get(message.getChatId());
        } else {
            user = userRepository.findById(message.getChatId()).get();
        }

        SendAnimation sendAnimation;
        if (LocalDateTime.now().getHour() > 22 || LocalDateTime.now().getHour() < 6) {
            sendAnimation = SendAnimation.builder()
                    .chatId(message.getChatId())
                    .animation(new InputFile("https://media0.giphy.com/media/v1.Y2lkPTc5MGI3NjExcnBuZDQxMTZzYzB5NWFqa2liNGFxMHV2c29jbGxkenlseHlqYXViMiZlcD12MV9pbnRlcm5hbF9naWZfYnlfaWQmY3Q9Zw/ReycznqpTfwuwefOl4/giphy.gif"))
                    .build();
        } else {
            sendAnimation = SendAnimation.builder()
                    .chatId(message.getChatId())
                    .animation(new InputFile("https://media1.giphy.com/media/v1.Y2lkPTc5MGI3NjExdnYwbWdmM3B6N2E3ZDJhaTBhNXVnMHkxMXE3Y21qNDg2azJreGY4eSZlcD12MV9pbnRlcm5hbF9naWZfYnlfaWQmY3Q9Zw/OojQx4M3zYUOk/giphy.gif"))
                    .build();
        }
        sendAnimation.setCaption((String.format("Твой профиль\n Имя: %s\n Описание: %s\n Город: %s\n Состояние аккаунта: %s\n Дата создания: %s",
                user.getUsername(), user.getDescription(), user.getCity(), user.getEnabled().equals(true) ? "Активен" : "Остановлен", user.getCreatedAt().format(dateTimeFormatter))));
        sendAnimation.setChatId(message.getChatId());
        sendAnimation.setReplyMarkup(replyKeyboardMarkup);

        messageUtils.sendGif(sendAnimation);
    }


    public void sendProfile(Message message) {
        User user = new User();
        if (userStorage.get(message.getChatId()) != null) {
            user = userStorage.get(message.getChatId());
        } else {
            user = userRepository.findById(message.getChatId()).get();
        }

        SendAnimation sendAnimation;
        if (LocalDateTime.now().getHour() > 22 || LocalDateTime.now().getHour() < 6) {
            sendAnimation = SendAnimation.builder()
                    .chatId(message.getChatId())
                    .animation(new InputFile("https://media0.giphy.com/media/v1.Y2lkPTc5MGI3NjExcnBuZDQxMTZzYzB5NWFqa2liNGFxMHV2c29jbGxkenlseHlqYXViMiZlcD12MV9pbnRlcm5hbF9naWZfYnlfaWQmY3Q9Zw/ReycznqpTfwuwefOl4/giphy.gif"))
                    .build();
        } else {
            sendAnimation = SendAnimation.builder()
                    .chatId(message.getChatId())
                    .animation(new InputFile("https://media1.giphy.com/media/v1.Y2lkPTc5MGI3NjExdnYwbWdmM3B6N2E3ZDJhaTBhNXVnMHkxMXE3Y21qNDg2azJreGY4eSZlcD12MV9pbnRlcm5hbF9naWZfYnlfaWQmY3Q9Zw/OojQx4M3zYUOk/giphy.gif"))
                    .build();
        }
        sendAnimation.setCaption((String.format("Твой профиль\n Имя: %s\n Описание: %s\n Город: %s\n Состояние аккаунта: %s\n Дата создания: %s",
                user.getUsername(), user.getDescription(), user.getCity(), user.getEnabled().equals(true) ? "Активен" : "Остановлен", user.getCreatedAt().format(dateTimeFormatter))));
        sendAnimation.setChatId(message.getChatId());
        sendAnimation.setReplyMarkup(user.getEnabled().equals(true) ? ProfileKeyBoardStop.getReplyKeyBoard() : ProfileKeyBoardStart.getReplyKeyBoard());
        messageUtils.sendGif(sendAnimation);
    }

}
