package ru.orders.exchange.storage.cache;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.stereotype.Component;
import ru.orders.exchange.model.User;

import java.util.concurrent.TimeUnit;

@Component
public class UserStorage {

    private final Cache<Long, User> users = Caffeine.newBuilder()
            .maximumSize(1000)
            .expireAfterWrite(30, TimeUnit.MINUTES)
            .build();

    public User get(Long userId) {
        return users.getIfPresent(userId);
    }

    public void save(Long userId, User user) {
        users.put(userId, user);
    }

    public boolean contains(Long userId) {
        return users.getIfPresent(userId) != null;
    }

    public void delete(Long userId) {
        users.invalidate(userId);
    }

    public void clear() {
        users.invalidateAll();
    }
}
