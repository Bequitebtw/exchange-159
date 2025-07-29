package ru.orders.exchange.storage;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

//Общий класс для всех хранения состояний
public class AbstractStateStorage<T> implements StateStorage<T> {

    protected final Map<Long, T> states = new ConcurrentHashMap<>();

    @Override
    public void remove(Long chatId) {
        states.remove(chatId);
    }

    @Override
    public void save(Long chatId, T state) {
        states.put(chatId, state);
    }

    @Override
    public T get(Long chatId) {
        return states.get(chatId);
    }

    @Override
    public boolean contains(Long chatId) {
        return states.containsKey(chatId);
    }
}
