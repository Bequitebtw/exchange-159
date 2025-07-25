package ru.orders.exchange.exchange.storage;

import org.springframework.stereotype.Component;
import ru.orders.exchange.exchange.service.ClothesService;
import ru.orders.exchange.exchange.states.ClotheState;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ClothesStorage implements Storage {
    private final Map<Long, ClotheState> clotheState = new ConcurrentHashMap<>();

    public ClotheState getUserState(Long userId) {
        return clotheState.getOrDefault(userId, ClotheState.CLOTHES);
    }

    public Boolean containsKey(Long userId) {
        return clotheState.containsKey(userId);
    }


    public void setState(Long userId, ClotheState state) {
        clotheState.put(userId, state);
    }

    @Override
    public void clear(Long chatId) {
        clotheState.remove(chatId);
    }
}
