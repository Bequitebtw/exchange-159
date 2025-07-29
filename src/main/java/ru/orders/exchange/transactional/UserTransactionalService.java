package ru.orders.exchange.transactional;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.orders.exchange.exception.UserNotFoundException;
import ru.orders.exchange.model.User;
import ru.orders.exchange.repository.UserRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserTransactionalService implements TransactionalService<User> {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    @Override
    public User findById(Long chatId) {
        return userRepository.findById(chatId).orElseThrow(() -> new UserNotFoundException(chatId));
    }

    @Transactional(readOnly = true)
    public User findByIdWithItems(Long chatId) {
        return userRepository.findByIdWithItems(chatId);
    }

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    public void save(User user) {
        userRepository.save(user);
    }

    @Override
    public void deleteById(Long chatId) {
        userRepository.deleteById(chatId);
    }
}
