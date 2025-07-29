package ru.orders.exchange.commands;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.orders.exchange.buttons.Button;
import ru.orders.exchange.keyboard.MainKeyboard;
import ru.orders.exchange.sender.MessageSender;
import ru.orders.exchange.utils.CacheCleaner;


@Service(Command.MENU)
@RequiredArgsConstructor
public class MenuCommand implements Command {
    private final MessageSender messageUtils;
    private final CacheCleaner cacheCleaner;

    @Override
    public void execute(Message message) {
        cacheCleaner.resetCache(message.getChatId());
        messageUtils.sendMessageWithKeyboardDown(message.getChatId(), String.format("%s - Профиль\n" +
                        "%s - Гардероб\n" +
                        "%s - Начать поиск\n" +
                        "%s - Оставить отзыв", Button.myProfile, Button.myClothes, Button.search, Button.review),
                MainKeyboard.getReplyKeyBoard());
    }

}
