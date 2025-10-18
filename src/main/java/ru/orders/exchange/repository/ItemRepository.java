package ru.orders.exchange.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.orders.exchange.model.Item;

import java.util.List;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {

    Item findByChatIdAndCount(Long chatId, Integer count);

    @Query("SELECT i FROM Item i LEFT JOIN FETCH i.images WHERE i.chatId = :chatId AND i.count = :count")
    Item findByChatIdAndCountWithImages(@Param("chatId") Long chatId, @Param("count") Integer count);


    void deleteByChatIdAndCount(Long chatId, Integer count);

    @Query("SELECT DISTINCT i FROM Item i LEFT JOIN FETCH i.images WHERE i.chatId = :chatId ORDER BY i.count ASC")
    List<Item> findAllByChatIdOrderByCountAsc(@Param("chatId") Long chatId);

    Boolean existsByChatIdAndCount(Long id, Integer count);
}
