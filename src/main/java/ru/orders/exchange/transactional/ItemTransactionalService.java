package ru.orders.exchange.transactional;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.orders.exchange.exception.ItemNotFoundException;
import ru.orders.exchange.model.Image;
import ru.orders.exchange.model.Item;
import ru.orders.exchange.repository.ItemRepository;

import java.util.List;

@RequiredArgsConstructor
@Service
public class ItemTransactionalService implements TransactionalService<Item> {
    private final ItemRepository itemRepository;

    @Override
    @Transactional(readOnly = true)
    public Item findById(Long chatId) {
        return itemRepository.findById(chatId).orElseThrow(() -> new ItemNotFoundException(chatId));
    }

    @Transactional(readOnly = true)
    public Item findByChatIdAndCountWithImages(Long chatId, Integer count) {
        return itemRepository.findByChatIdAndCountWithImages(chatId, count);
    }

    @Transactional(readOnly = true)
    public Item findByChatIdAndCount(Long chatId, Integer count) {
        return itemRepository.findByChatIdAndCount(chatId, count);
    }

    @Transactional
    public void deleteByChatIdAndCount(Long chatId, Integer count) {
        itemRepository.deleteByChatIdAndCount(chatId, count);
    }

    @Transactional(readOnly = true)
    public boolean existsByChatIdAndCount(Long chatId, Integer count) {
        return itemRepository.existsByChatIdAndCount(chatId, count);
    }

    @Override
    @Transactional
    public void save(Item item) {
        itemRepository.save(item);
    }

    @Transactional(readOnly = true)
    public List<Item> findAllByChatIdOrderByCountAsc(Long chatId) {
        return itemRepository.findAllByChatIdOrderByCountAsc(chatId);
    }

    @Transactional
    @Override
    public void deleteById(Long chatId) {
        itemRepository.deleteById(chatId);
    }
}
