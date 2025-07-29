package ru.orders.exchange.storage;

import org.apache.commons.lang3.tuple.Pair;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class AbstractStepStorage<C, T, V> implements StepStorage<C, T, V> {
    private final Map<C, Pair<T, V>> steps = new ConcurrentHashMap<>();

    @Override
    public void remove(C chatId) {
        steps.remove(chatId);
    }

    @Override
    public void save(C chatId, Pair<T, V> pair) {
        steps.put(chatId, pair);
    }

    @Override
    public Pair<T, V> get(C chatId) {
        return steps.get(chatId);
    }

    @Override
    public boolean contains(C chatId) {
        return steps.containsKey(chatId);
    }

    @Override
    public T getLeft(C chatId) {
        return steps.get(chatId).getLeft();
    }

    @Override
    public V getRight(C chatId) {
        return steps.get(chatId).getRight();
    }
}
