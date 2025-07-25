package ru.orders.exchange.exchange.storage;

import org.springframework.stereotype.Component;
import ru.orders.exchange.exchange.model.Item;
import ru.orders.exchange.exchange.service.ItemService;
import ru.orders.exchange.exchange.states.ItemState;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ItemStorage implements Storage {
    private final Map<Long, Map<Item, ItemState>> states = new ConcurrentHashMap<>();

    public Item getItemByIdAndCount(Long chatId, Integer count) {
        return states.values().stream()
                .flatMap(innerMap -> innerMap.keySet().stream())
                .filter(item -> item.getCount() != null && item.getCount().equals(count))
                .findFirst().orElseGet(null);
    }

    public ItemState getItemStateByIdAndItem(Long chatId, Item item) {
        return states.get(chatId).get(item);
    }

    public void setState(Long userId, Item item, ItemState state) {
        states.put(userId, Map.of(item, state));
    }


    public boolean contains(Long chatId) {
        return states.containsKey(chatId);
    }

    @Override
    public void clear(Long chatId) {
        states.remove(chatId);
    }


}
