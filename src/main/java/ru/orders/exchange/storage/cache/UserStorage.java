package ru.orders.exchange.storage.cache;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import org.springframework.stereotype.Component;
import ru.orders.exchange.model.User;

import java.util.concurrent.TimeUnit;


//Просто кэш пользователей, можно будет сделать также с вещами чтобы не запрашивать из базы
@Component
public class UserStorage {
    private final Cache<Long, User> users = CacheBuilder.newBuilder()
            .maximumSize(1000) // максимум 1000 пользователей
            .expireAfterWrite(30, TimeUnit.MINUTES) // удалять через 30 минут после записи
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
