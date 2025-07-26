package ru.orders.exchange.storage.state;

import org.springframework.stereotype.Component;
import ru.orders.exchange.states.ItemState;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Component
public class RefillItemStateStorage implements StateStorage {
    private final Map<Long, Map<Integer, ItemState>> refillItemStates = new HashMap<>();

    public void remove(Long chatId) {
        refillItemStates.remove(chatId);
    }

    public void setState(Long chatId, Integer count, ItemState state) {
        refillItemStates.computeIfAbsent(chatId, k -> new HashMap<>()).put(count, state);
    }

    public ItemState getState(Long chatId, Integer count) {
        return Optional.ofNullable(refillItemStates.get(chatId))
                .map(states -> states.get(count))
                .orElse(ItemState.START);
    }

    public void resetState(Long chatId, Integer count) {
        setState(chatId, count, ItemState.START);
    }

    @Override
    public void clear(Long chatId) {
        refillItemStates.remove(chatId);
    }
}