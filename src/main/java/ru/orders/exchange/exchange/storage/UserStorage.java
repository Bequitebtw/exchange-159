package ru.orders.exchange.exchange.storage;

import org.springframework.stereotype.Component;
import ru.orders.exchange.exchange.model.User;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class UserStorage implements Storage {
    private final Map<Long, User> users = new ConcurrentHashMap<>();

    public User getUser(Long userId) {
        return users.get(userId);
    }

    public void setUser(Long userId, User user) {
        users.put(userId, user);
    }

    public boolean contains(Long userId) {
        return users.containsKey(userId);
    }
    @Override
    public void clear(Long chatId) {

    }

}
