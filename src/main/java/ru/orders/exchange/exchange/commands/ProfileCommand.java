package ru.orders.exchange.exchange.commands;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendAnimation;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.orders.exchange.exchange.keyboard.ProfileKeyBoardStart;
import ru.orders.exchange.exchange.keyboard.ProfileKeyBoardStop;
import ru.orders.exchange.exchange.model.User;
import ru.orders.exchange.exchange.repository.UserRepository;
import ru.orders.exchange.exchange.service.MessageUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Component(Command.PROFILE)
@RequiredArgsConstructor
public class ProfileCommand implements Command {
    private final UserRepository userRepository;
    private final MessageUtils messageUtils;
    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm dd.MM.yyyy");

    @Override
    public void execute(Message message) {
        Optional<User> optionalUser = userRepository.findById(message.getChatId());
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            sendProfile(message, user);
        }
    }

    public void sendProfile(Message message, User user) {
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
