package ru.orders.exchange.storage.cache;

import org.springframework.stereotype.Component;
import ru.orders.exchange.model.User;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class UserStorage {
    private final Map<Long, User> users = new ConcurrentHashMap<>();

    public User get(Long userId) {
        return users.get(userId);
    }

    public void save(Long userId, User user) {
        users.put(userId, user);
    }

    public boolean contains(Long userId) {
        return users.containsKey(userId);
    }

}
