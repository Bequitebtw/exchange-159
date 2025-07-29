package ru.orders.exchange.storage.cache;

import org.springframework.stereotype.Component;
import ru.orders.exchange.model.Item;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ItemStorage {
    private final Map<Long, List<Item>> items = new ConcurrentHashMap<>();

    public List<Item> get(Long chatId) {
        return items.get(chatId);
    }

    public void setCollection(Long id,List<Item>items){

    }

    public void setItemByCount(Long chatId, Item item, Integer count) {
        Item oldItem = items.get(chatId).stream().filter(item1 -> item1.getCount() == count).findFirst().get();
        oldItem = item;
    }

    public Item getItemByCount(Long chatId, Integer count) {
        return items.get(chatId).stream().filter(item1 -> item1.getCount() == count).findFirst().get();
    }

    public void save(Long chatId, Item item) {
        if (items.containsKey(chatId)) {
            items.get(chatId).add(item);
        } else {
            List<Item> itemList = new ArrayList<>();
            itemList.add(item);
            items.put(chatId, itemList);
        }
    }

    public boolean contains(Long chatId) {
        return items.containsKey(chatId);
    }

}
