package ru.orders.exchange.config;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.orders.exchange.model.Category;
import ru.orders.exchange.repository.CategoryRepository;
import ru.orders.exchange.repository.ImageRepository;
import ru.orders.exchange.repository.ItemRepository;
import ru.orders.exchange.repository.UserRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ItemRepository itemRepository;
    private final ImageRepository imageRepository;

    @PostConstruct
    public void init() {
        initCategories();
    }

    protected void initCategories() {
        if (categoryRepository.count() == 0) {
            Category outerwear = new Category();
            outerwear.setName("Куртка");

            Category shorts = new Category();
            shorts.setName("Шорты");

            Category shoes = new Category();
            shoes.setName("Обувь");

            Category tShirts = new Category();
            tShirts.setName("Футболка");

            Category sweaters = new Category();
            sweaters.setName("Толстовка");

            Category accessories = new Category();
            accessories.setName("Аксессуары");

            Category pants = new Category();
            pants.setName("Штаны");
            categoryRepository.saveAll(List.of(outerwear, shorts, shoes, tShirts, sweaters, accessories,pants));
        }
    }

}
