package ru.orders.exchange.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.orders.exchange.buttons.Button;
import ru.orders.exchange.commands.Command;
import ru.orders.exchange.exception.UserNotFoundException;
import ru.orders.exchange.model.State;
import ru.orders.exchange.model.User;
import ru.orders.exchange.repository.UserRepository;
import ru.orders.exchange.storage.cache.UserStorage;
import ru.orders.exchange.storage.state.MainStateStorage;
import ru.orders.exchange.utils.MessageUtils;

import java.util.Map;


@Service
@RequiredArgsConstructor
public class UpdateConsumer implements LongPollingSingleThreadUpdateConsumer {
    private final UserRepository userRepository;
    //кэш пользователей
    private final UserStorage userStorage;
    //хранилище главного состояния
    private final MainStateStorage mainStateStorage;
    //ничего не нужно добавлять удалять
    private final Map<String, StateService> states;
    //помощь в отправке сообщений
    private final MessageUtils messageUtils;

    @Override
    @Transactional
    public void consume(Update update) {
        Message message = update.getMessage();
        if (initializeUser(message)) {
            states.get(mainStateStorage.getUserState(message.getChatId()).toString()).doWork(message);
            return;
        }
        if (checkBack(message)) {
            states.get(mainStateStorage.getUserState(message.getChatId()).toString()).doWork(message);
            return;
        }
        if (checkState(message)) {
            states.get(mainStateStorage.getUserState(message.getChatId()).toString()).doWork(message);
            return;
        }
        if (setState(message)) {
            states.get(mainStateStorage.getUserState(message.getChatId()).toString()).doWork(message);
            return;
        }
        messageUtils.sendErrorCommand(message.getChatId());
    }


    public boolean initializeUser(Message message) {
        if (!userStorage.contains(message.getChatId())) {
            if (userRepository.existsById(message.getChatId())) {
                User user = userRepository.findById(message.getChatId()).orElseThrow(() -> new UserNotFoundException(message.getChatId()));
                userStorage.save(message.getChatId(), user);
                return false;
            } else {
                mainStateStorage.save(message.getChatId(), State.REGISTER);
                return true;
            }

        }
        return false;
    }

    public boolean checkBack(Message message) {
        if (message.hasText()) {
            if (message.getText().equals(Button.backToMenu) || message.getText().equals(Command.MENU) || message.getText().equals(Command.START)) {
                mainStateStorage.save(message.getChatId(), State.MENU);
                return true;
            }
        }
        return false;
    }

    public boolean checkState(Message message) {
        return mainStateStorage.contains(message.getChatId());
    }

    private boolean setState(Message message) {
        if (!message.hasText()) {
            return false;
        }
        String text = message.getText();
        if (text.equals(Button.backToMenu) || text.equals(Command.MENU)) {
            mainStateStorage.save(message.getChatId(), State.MENU);
            return true;
        }
        if (text.equals(Button.myProfile) || text.equals(Command.PROFILE)) {
            mainStateStorage.save(message.getChatId(), State.PROFILE);
            return true;
        }
        if (text.equals(Button.myClothes) || text.equals(Command.CLOTHES)) {
            mainStateStorage.save(message.getChatId(), State.CLOTHES);
            return true;
        }
        if (text.equals(Button.review) || text.equals(Command.REVIEW)) {
            mainStateStorage.save(message.getChatId(), State.REVIEW);
            return true;
        }
        return false;
    }
}
