package ru.orders.exchange.transactional;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.orders.exchange.model.Item;
import ru.orders.exchange.repository.ItemRepository;
import ru.orders.exchange.storage.cache.ItemStorage;

import java.util.List;

@RequiredArgsConstructor
@Service
public class ItemTransactionalService {

    private final ItemRepository itemRepository;
    private final ItemStorage itemStorage;

    public boolean contains(Long chatId) {
        return itemStorage.contains(chatId);
        // Проверяем, есть ли хотя бы один Item с таким chatId
    }

    public boolean contains(Long chatId,Integer count) {
        return itemStorage.contains(chatId,count);
        // Проверяем, есть ли хотя бы один Item с таким chatId
    }

    // 🔹 Получение одного Item по chatId + count
    @Transactional(readOnly = true)
    public Item findByChatIdAndCount(Long chatId, Integer count) {
        // сначала кэш
        Item cached = itemStorage.getItem(chatId, count);
        if (cached != null) {
            System.out.println("⚡ Вещь взята из кэша: " + chatId + "-" + count);
            return cached;
        }

        // если нет в кэше, из базы
        Item item = itemRepository.findByChatIdAndCount(chatId, count);
        if (item == null) return null;

        itemStorage.saveItem(item);
        System.out.println("⚡ Вещь взята из базы и добавлено в кэш: " + chatId + "-" + count);
        return item;
    }

    // 🔹 Сохранение / обновление Item
    @Transactional
    public Item save(Item item) {
        Item saved = itemRepository.save(item);
        itemStorage.saveItem(saved); // обновляем кэш
        System.out.println("💾 Вещь сохранена в базу и обновлен кэш: " + saved.getChatId() + "-" + saved.getCount());
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Item> findAllByChatIdOrderByCountAsc(Long chatId) {
        // пробуем собрать список из кэша
        List<Item> cachedList = itemStorage.getAllByChatId(chatId);
        if (!cachedList.isEmpty()) {
            System.out.println("💾 Список гардероба загружен из кэша=" + chatId);
            return cachedList;
        }

        // если нет в кэше, загружаем из базы
        List<Item> list = itemRepository.findAllByChatIdOrderByCountAsc(chatId);
        // кладём каждый Item в кэш
        list.forEach(itemStorage::saveItem);

        System.out.println("💾 Список гардероба загружен из базы=" + chatId);
        return list;
    }


    // 🔹 Удаление Item
    @Transactional
    public void deleteByChatIdAndCount(Long chatId, Integer count) {
        itemRepository.deleteByChatIdAndCount(chatId, count);
        itemStorage.deleteItem(chatId, count); // удаляем из кэша
        System.out.println("🗑️ Удаляем из базы и кэша: " + chatId + "-" + count);
    }

    // 🔹 Получение всех Item по chatId
    @Transactional(readOnly = true)
    public List<Item> findAllByChatId(Long chatId) {
        List<Item> cachedList = itemStorage.getAllByChatId(chatId);
        if (!cachedList.isEmpty()) {
            System.out.println("⚡ Взято список из кэша: " + chatId);
            return cachedList;
        }

        List<Item> list = itemRepository.findAllByChatIdOrderByCountAsc(chatId);
        list.forEach(itemStorage::saveItem); // кладём все в кэш
        System.out.println("💾 Взято список из базы и добавлено в кэш: " + chatId);
        return list;
    }
}
