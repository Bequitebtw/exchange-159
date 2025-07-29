package ru.orders.exchange.storage;


//Интерфейс для классов хранения пользователей
public interface Storage<T> {
    void remove(T chatId);

    void add(T chatId);

    boolean contains(T chatId);
}
