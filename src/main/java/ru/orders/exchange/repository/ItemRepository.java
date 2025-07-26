package ru.orders.exchange.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.orders.exchange.model.Item;

import java.util.List;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {

    Item findByChatIdAndCount(Long chatId, Integer count);

    void deleteByChatIdAndCount(Long chatId, Integer count);

    List<Item> findAllByChatIdOrderByCountAsc(Long chatId);

    Boolean existsByChatIdAndCount(Long id, Integer count);
}
