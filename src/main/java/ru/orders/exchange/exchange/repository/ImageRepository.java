package ru.orders.exchange.exchange.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.orders.exchange.exchange.model.Image;

public interface ImageRepository extends JpaRepository<Image, Long> {

}
