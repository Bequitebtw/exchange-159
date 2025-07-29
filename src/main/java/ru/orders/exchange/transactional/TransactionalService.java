package ru.orders.exchange.transactional;

public interface TransactionalService<T> {
    T findById(Long chatId);

    void save(T t);

    void deleteById(Long chatId);
}
