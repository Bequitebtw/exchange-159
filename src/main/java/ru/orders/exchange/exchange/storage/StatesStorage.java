package ru.orders.exchange.exchange.storage;

import org.springframework.stereotype.Component;
import ru.orders.exchange.exchange.model.State;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class StatesStorage implements Storage {
    private final Map<Long, State> states = new ConcurrentHashMap<>();

    public State getUserState(Long userId) {
        return states.getOrDefault(userId, State.MAIN_MENU);
    }

    public void setState(Long userId, State state) {
        states.put(userId, state);
    }

    @Override
    public void clear(Long chatId) {

    }
}
