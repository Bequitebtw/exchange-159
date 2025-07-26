package ru.orders.exchange.storage.state;

import org.springframework.stereotype.Component;
import ru.orders.exchange.model.State;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class MainStateStorage implements StateStorage {
    private final Map<Long, State> states = new ConcurrentHashMap<>();

    public State getUserState(Long userId) {
        return states.get(userId);
    }

    public boolean contains(Long userId) {
        return states.containsKey(userId);
    }


    @Override
    public void clear(Long chatId) {
        states.remove(chatId);
    }

    public void save(Long chatId, State state) {
        states.put(chatId, state);
    }
}
