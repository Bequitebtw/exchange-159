package ru.orders.exchange.transactional;

import ru.orders.exchange.model.User;

public interface TransactionalService<T> {
    T findById(Long chatId);

    T save(T t);

    void deleteById(Long chatId);
}
