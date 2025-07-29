package ru.orders.exchange.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.orders.exchange.model.Image;

public interface ImageRepository extends JpaRepository<Image, Long> {
    Image findByItemChatIdAndItemCount(Long chatId, Integer count);
}
