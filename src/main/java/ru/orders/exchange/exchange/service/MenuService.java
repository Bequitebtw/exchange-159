package ru.orders.exchange.exchange.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.orders.exchange.exchange.commands.Command;
import ru.orders.exchange.exchange.keyboard.MainKeyBoard;

import java.util.Map;

@Component(StatesService.MAIN_MENU)
@RequiredArgsConstructor
public class MenuService implements StatesService {
    private final Map<String, Command> commands;
    private final MessageUtils messageUtils;

    @Override
    public void doWork(Message message) {
        handleCommand(message);
    }

    public void handleCommand(Message message) {
        String text = message.getText();
        if (commands.get(text) == null) {
            errorCommand(message);
        } else {
            Command command = commands.get(text);
            command.execute(message);
        }
    }

    public void errorCommand(Message message) {
        messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Такой команды нет!", MainKeyBoard.getReplyKeyBoard());
    }
}
