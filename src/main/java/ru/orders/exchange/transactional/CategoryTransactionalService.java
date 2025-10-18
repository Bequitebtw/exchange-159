package ru.orders.exchange.transactional;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.orders.exchange.exception.CategoryNotFoundException;
import ru.orders.exchange.model.Category;
import ru.orders.exchange.repository.CategoryRepository;

@RequiredArgsConstructor
@Service
public class CategoryTransactionalService implements TransactionalService<Category> {
    private final CategoryRepository categoryRepository;

    @Transactional(readOnly = true)
    @Override
    public Category findById(Long categoryId) {
        return categoryRepository.findById(categoryId).orElseThrow(() -> new CategoryNotFoundException(categoryId));
    }

    @Transactional(readOnly = true)
    public Category findByName(String categoryName) {
        return categoryRepository.findByName(categoryName);
    }

    @Transactional
    @Override
    public Category save(Category category) {
        return categoryRepository.save(category);
    }

    @Transactional
    @Override
    public void deleteById(Long categoryId) {
        categoryRepository.deleteById(categoryId);
    }
}
