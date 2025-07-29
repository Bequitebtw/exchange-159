package ru.orders.exchange.commands;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendAnimation;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.orders.exchange.keyboard.HomeSingleKeyboard;
import ru.orders.exchange.sender.MessageSender;

import java.io.File;

@Service(Command.HELP)
@RequiredArgsConstructor
public class HelpCommand implements Command {
    private final MessageSender messageSender;

    @Override
    public void execute(Message message) {
        File mp4File = new File("src/main/resources/animations/sherlock-benedict-cumberbatch.mp4");
        SendAnimation sendAnimation = SendAnimation.builder()
                .chatId(message.getChatId())
                .animation(new InputFile(mp4File))
                .caption("").build();
        messageSender.sendGif(sendAnimation);
        messageSender.sendMessageWithKeyboardDown(message.getChatId(), String.format("Если что-то сломалось нажимать кнопку домой ⬇\uFE0F"), HomeSingleKeyboard.getReplyKeyBoard());
    }
}
