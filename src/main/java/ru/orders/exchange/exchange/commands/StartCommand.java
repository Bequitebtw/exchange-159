package ru.orders.exchange.exchange.commands;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.telegram.telegrambots.meta.api.methods.send.SendAnimation;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.orders.exchange.exchange.service.MessageUtils;

@Service(Command.START)
@RequiredArgsConstructor
@Transactional
public class StartCommand implements Command {
    private final MessageUtils messageUtils;
    private final MenuCommand menuCommand;

    @Override
    public void execute(Message message) {
        SendAnimation sendAnimation = SendAnimation.builder()
                .chatId(message.getChatId())
                .animation(new InputFile("https://media4.giphy.com/media/v1.Y2lkPTc5MGI3NjExdmVud203aThnZzJyM2ZudDhwMmJ5azc5dHI5dXJ3aWZobTQ1bjQ2MyZlcD12MV9pbnRlcm5hbF9naWZfYnlfaWQmY3Q9Zw/ftmAB5c1bOBSYEnnSf/giphy.gif"))
                .caption("Тебя приветствует Exchange 159 СУЧКА!").build();
        messageUtils.sendGif(sendAnimation);
        menuCommand.execute(message);
    }
}
