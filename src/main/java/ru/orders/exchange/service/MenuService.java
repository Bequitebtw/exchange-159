package ru.orders.exchange.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.orders.exchange.buttons.Button;
import ru.orders.exchange.keyboard.MainKeyBoard;
import ru.orders.exchange.storage.state.StateStorage;
import ru.orders.exchange.utils.MessageUtils;

import java.util.List;

@Component(StateService.MAIN_MENU)
@RequiredArgsConstructor
public class MenuService implements StateService {
    private final MessageUtils messageUtils;
    private final List<StateStorage> stateStorages;

    @Override
    public void doWork(Message message) {
        stateStorages.forEach(storage -> storage.clear(message.getChatId()));
        messageUtils.sendMessageWithKeyboardDown(message.getChatId(), String.format("%s - Профиль\n" +
                        "%s - Гардероб\n" +
                        "%s - Начать поиск\n" +
                        "%s - Оставить отзыв", Button.myProfile, Button.myClothes, Button.startSearch, Button.review),
                MainKeyBoard.getReplyKeyBoard());
    }

}
