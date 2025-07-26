package ru.orders.exchange.storage.state;

import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ReviewStateStorage implements StateStorage {
    private final Set<Long> reviewStates = ConcurrentHashMap.newKeySet();

    public boolean contains(Long chatId) {
        return reviewStates.contains(chatId);
    }

    public void add(Long chatId) {
        reviewStates.add(chatId);
    }

    public void remove(Long chatId) {
        reviewStates.remove(chatId);
    }

    @Override
    public void clear(Long chatId) {
        reviewStates.remove(chatId);
    }
}
