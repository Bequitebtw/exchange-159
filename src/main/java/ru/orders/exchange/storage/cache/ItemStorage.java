package ru.orders.exchange.storage.cache;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.stereotype.Component;
import ru.orders.exchange.model.Item;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class ItemStorage {
//    private final Map<Long, List<Item>> items = new ConcurrentHashMap<>();
//
//    public List<Item> get(Long chatId) {
//        return items.get(chatId);
//    }
//
//    public void setCollection(Long id,List<Item>items){
//
//    }
//
//    public void setItemByCount(Long chatId, Item item, Integer count) {
//        Item oldItem = items.get(chatId).stream().filter(item1 -> item1.getCount() == count).findFirst().get();
//        oldItem = item;
//    }
//
//    public Item getItemByCount(Long chatId, Integer count) {
//        return items.get(chatId).stream().filter(item1 -> item1.getCount() == count).findFirst().get();
//    }
//
//    public void save(Long chatId, Item item) {
//        if (items.containsKey(chatId)) {
//            items.get(chatId).add(item);
//        } else {
//            List<Item> itemList = new ArrayList<>();
//            itemList.add(item);
//            items.put(chatId, itemList);
//        }
//    }
//
//    public boolean contains(Long chatId) {
//        return items.containsKey(chatId);
//    }
    private final Cache<String, Item> items;

    public ItemStorage() {
        this.items = Caffeine.newBuilder()
                .expireAfterWrite(90, TimeUnit.MINUTES)
                .maximumSize(1000)
                .build();
    }

    public boolean contains(Long chatId,Long count){
        return items.getIfPresent(chatId + "-" + count) != null;
    }

    public boolean contains(Long chatId) {
        return items.asMap().keySet().stream()
                .anyMatch(key -> key.startsWith(chatId + "-"));
    }

    // Получаем товар по chatId и count
    public Item getItem(Long chatId, Integer count) {
        return items.getIfPresent(chatId + "-" + count);
    }

    // Сохраняем/обновляем товар
    public void saveItem(Item item) {
        String key = item.getChatId() + "-" + item.getCount();
        items.put(key, item);
    }

    // Удаляем товар
    public void deleteItem(Long chatId, Integer count) {
        items.invalidate(chatId + "-" + count);
    }

    // Проверка наличия
    public boolean contains(Long chatId, Integer count) {
        return items.getIfPresent(chatId + "-" + count) != null;
    }

    // Получение всех товаров по chatId (если нужно)
    public List<Item> getAllByChatId(Long chatId) {
        return items.asMap().values().stream()
                .filter(item -> item.getChatId().equals(chatId))
                .toList();
    }

    // Очистка всего кэша
    public void clear() {
        items.invalidateAll();
    }
}
