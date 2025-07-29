package ru.orders.exchange.commands;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendAnimation;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.orders.exchange.sender.MessageSender;
import ru.orders.exchange.utils.CacheCleaner;

@Service(Command.POIZON)
@RequiredArgsConstructor
public class PoizonCommand implements Command {
    private final MessageSender messageSender;
    private final MenuCommand menuCommand;
    private final CacheCleaner cacheCleaner;
    @Override
    public void execute(Message message) {
        cacheCleaner.resetCache(message.getChatId());
        SendAnimation sendAnimation = SendAnimation.builder()
                .chatId(message.getChatId())
                .animation(new InputFile("https://media4.giphy.com/media/v1.Y2lkPTc5MGI3NjExdmVud203aThnZzJyM2ZudDhwMmJ5azc5dHI5dXJ3aWZobTQ1bjQ2MyZlcD12MV9pbnRlcm5hbF9naWZfYnlfaWQmY3Q9Zw/ftmAB5c1bOBSYEnnSf/giphy.gif"))
                .caption("Тебя приветствует Exchange 159 СУЧКА! t.me/orders_159").build();
        messageSender.sendGif(sendAnimation);
        menuCommand.execute(message);
    }
}
