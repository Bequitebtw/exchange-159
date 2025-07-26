package ru.orders.exchange.commands;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.orders.exchange.buttons.Button;
import ru.orders.exchange.keyboard.MainKeyBoard;
import ru.orders.exchange.utils.MessageUtils;
import ru.orders.exchange.storage.state.StateStorage;

import java.util.List;


@Service(Command.MENU)
@RequiredArgsConstructor
@Transactional
public class MenuCommand implements Command {
    private final MessageUtils messageUtils;
    private final List<StateStorage> stateStorages;

    @Override
    public void execute(Message message) {
        stateStorages.forEach(storage -> storage.clear(message.getChatId()));
        messageUtils.sendMessageWithKeyboardDown(message.getChatId(), String.format("%s - Профиль\n" +
                        "%s - Гардероб\n" +
                        "%s - Начать поиск\n" +
                        "%s - Оставить отзыв", Button.myProfile, Button.myClothes, Button.startSearch, Button.review),
                MainKeyBoard.getReplyKeyBoard());
    }
}
