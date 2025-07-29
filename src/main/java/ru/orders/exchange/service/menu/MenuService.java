package ru.orders.exchange.service.menu;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.orders.exchange.buttons.Hint;
import ru.orders.exchange.keyboard.MainKeyboard;
import ru.orders.exchange.storage.StateStorage;
import ru.orders.exchange.storage.StepStorage;
import ru.orders.exchange.storage.Storage;
import ru.orders.exchange.sender.MessageSender;

import java.util.List;


//Команда /menu или кнопка домой - удаляет все states из классов имплементирующих интерфейс StateStorage
@Component(StateService.MAIN_MENU)
@RequiredArgsConstructor
public class MenuService implements StateService {
    private final MessageSender messageUtils;
    private final List<StateStorage> stateStorage;
    private final List<Storage<Long>> storage;
    private final List<StepStorage> stepStorage;

    @Override
    public void doWork(Message message) {
        stateStorage.forEach(stateStorage -> stateStorage.remove(message.getChatId()));
        storage.forEach(storage -> storage.remove(message.getChatId()));
        stepStorage.forEach(storage -> storage.remove(message.getChatId()));
        messageUtils.sendMessageWithKeyboardDown(message.getChatId(), Hint.profileHint,
                MainKeyboard.getReplyKeyBoard());
    }

}
