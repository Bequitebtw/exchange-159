package ru.orders.exchange.exchange.storage;

import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;


@Component
public class RefillItemUserStorage implements Storage {
    Set<Long> refillItemUserStates = ConcurrentHashMap.newKeySet();

    @Override
    public void clear(Long chatId) {
        refillItemUserStates.remove(chatId);
    }

    public Boolean contains(Long chatId) {
        return refillItemUserStates.contains(chatId);
    }

    public void setState(Long chatId) {
        refillItemUserStates.add(chatId);
    }
}
