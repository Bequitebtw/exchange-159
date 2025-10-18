package ru.orders.exchange.commands;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.orders.exchange.keyboard.HomeSingleKeyboard;
import ru.orders.exchange.sender.MessageSender;

@Service(Command.ABOUT)
@RequiredArgsConstructor
public class AboutCommand implements Command {
    private final MessageSender messageSender;

    @Override
    public void execute(Message message) {
        messageSender.sendMessageWithKeyboardDown(message.getChatId(),
                "Exchange 159 - это бот для обмена вещами между пользователями. " +
                        "Вы можете добавлять вещи в свой гардероб, просматривать вещи других пользователей и обмениваться ими.\n\n" +
                        "Если у вас есть вопросы или предложения, вы можете связаться с администрацией бота по ссылке: t.me/orders_159",
                HomeSingleKeyboard.getReplyKeyBoard());
    }
}
