package ru.orders.exchange.storage;

import org.apache.commons.lang3.tuple.Pair;

public interface StepStorage<C, T, V> {
    void remove(C chatId);

    void save(C chatId, Pair<T, V> pair);

    Pair<T, V> get(C chatId);

    boolean contains(C chatId);

    public T getLeft(C chatId);

    public V getRight(C chatId);
}
