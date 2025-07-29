package ru.orders.exchange.storage;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

//Общий класс для хранения пользователей
public class AbstractStorage<T> implements Storage<T> {
    private final Set<T> storage = ConcurrentHashMap.newKeySet();

    @Override
    public void remove(T chatId) {
        storage.remove(chatId);
    }

    @Override
    public void add(T chatId) {
        storage.add(chatId);
    }

    @Override
    public boolean contains(T chatId) {
        return storage.contains(chatId);
    }
}
