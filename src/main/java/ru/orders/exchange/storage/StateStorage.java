package ru.orders.exchange.storage;


//Интерфейс для классов хранения состояний
public interface StateStorage<T> {

    void remove(Long chatId);

    void save(Long chatId, T state);

    T get(Long chatId);

    boolean contains(Long chatId);
}
