package ru.orders.exchange.exchange.commands;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.orders.exchange.exchange.keyboard.MainKeyBoard;
import ru.orders.exchange.exchange.service.MessageUtils;

@Service(Command.INFO)
@RequiredArgsConstructor
public class InfoCommand implements Command {
    private final MessageUtils messageUtils;

    @Override
    public void execute(Message message) {
        messageUtils.sendMessageWithKeyboardDown(message.getChatId(), String.format(
                        "Все доступные команды\n%s - Все доступные команды\n%s - Главное меню\n%s - Остановить поиск твоей анкеты" +
                                "\n%s - Заполнить профиль по новой\n%s - Ваши вещи\n%s - Пасхалк\n",
                        Command.INFO, Command.MENU, Command.STOP, Command.REFILL, Command.CLOTHES, Command.START)
                , MainKeyBoard.getReplyKeyBoard());
    }
}
