package ru.orders.exchange.storage.state;

import org.springframework.stereotype.Component;
import ru.orders.exchange.states.ClotheState;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ClothesStateStorage implements StateStorage{
    private final Map<Long, ClotheState> clotheState = new ConcurrentHashMap<>();

    public ClotheState getUserState(Long userId) {
        return clotheState.getOrDefault(userId, ClotheState.CLOTHES);
    }

    public Boolean containsKey(Long userId) {
        return clotheState.containsKey(userId);
    }


    @Override
    public void clear(Long chatId) {
        clotheState.remove(chatId);
    }

    public void save(Long chatId, ClotheState state) {
        clotheState.put(chatId, state);
    }
}
