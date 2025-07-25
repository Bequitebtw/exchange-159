package ru.orders.exchange.exchange.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.orders.exchange.exchange.model.Category;


public interface CategoryRepository extends JpaRepository<Category, Long> {
    Category findByName(String name);
}
