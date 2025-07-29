package ru.orders.exchange.storage.menu;

import org.springframework.stereotype.Component;
import ru.orders.exchange.states.WardrobeState;
import ru.orders.exchange.storage.AbstractStateStorage;

//Когда зашел в гардероб
@Component
public class WardrobeStateStorage extends AbstractStateStorage<WardrobeState> {
    @Override
    public WardrobeState get(Long chatId) {
        if (super.contains(chatId)) {
            return super.get(chatId);
        }
        return WardrobeState.MAIN;
    }

}
