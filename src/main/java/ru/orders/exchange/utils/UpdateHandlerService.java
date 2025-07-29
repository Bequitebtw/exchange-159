package ru.orders.exchange.utils;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.orders.exchange.buttons.Button;
import ru.orders.exchange.commands.Command;
import ru.orders.exchange.exception.UserNotFoundException;
import ru.orders.exchange.model.User;
import ru.orders.exchange.repository.UserRepository;
import ru.orders.exchange.sender.MessageSender;
import ru.orders.exchange.service.menu.StateService;
import ru.orders.exchange.states.MainState;
import ru.orders.exchange.storage.cache.UserStorage;
import ru.orders.exchange.storage.menu.MainStateStorage;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class UpdateHandlerService {

    private final UserRepository userRepository;
    //кэш пользователей
    private final UserStorage userStorage;
    //хранилище главного состояния
    private final MainStateStorage mainStateStorage;
    //Все бины которые имплементируют StateService
    private final Map<String, StateService> states;
    private final Map<String, Command> commands;
    //помощь в отправке сообщений
    private final MessageSender messageUtils;
    private final PerUserTaskExecutor perUserTaskExecutor;

    @Async
    public void processUpdate(Update update) {
        if (update == null) {
            System.out.println("UPDATE IS NULL");
        }
        assert update != null;
        perUserTaskExecutor.submit(update.getMessage().getChatId(), () -> {
            Message message = update.getMessage();
            if (initializeUser(message)) {
                states.get(mainStateStorage.get(message.getChatId()).toString()).doWork(message);
                return;
            }
            if (message.hasText()) {
                if (message.getText().equals(Button.home) || message.getText().equals(Command.START)) {
                    commands.get(Command.MENU).execute(message);
                    return;
                }
                if (commands.containsKey(message.getText())) {
                    commands.get(message.getText()).execute(message);
                    return;
                }
            }
//            if (checkBack(message)) {
//                states.get(mainStateStorage.get(message.getChatId()).toString()).doWork(message);
//                return;
//            }
            if (checkState(message)) {
                states.get(mainStateStorage.get(message.getChatId()).toString()).doWork(message);
                return;
            }
            if (setState(message)) {
                states.get(mainStateStorage.get(message.getChatId()).toString()).doWork(message);
                return;
            }
            messageUtils.sendErrorCommand(message.getChatId());
        });
    }


    public boolean initializeUser(Message message) {
        if (!userStorage.contains(message.getChatId())) {
            if (userRepository.existsById(message.getChatId())) {
                User user = userRepository.findById(message.getChatId()).orElseThrow(() -> new UserNotFoundException(message.getChatId()));
                userStorage.save(message.getChatId(), user);
                return false;
            } else {
                mainStateStorage.save(message.getChatId(), MainState.REGISTER);
                return true;
            }

        }
        return false;
    }

//    public boolean checkBack(Message message) {
//        if (message.hasText()) {
//            if (message.getText().equals(Button.home) || message.getText().equals(Command.MENU) || message.getText().equals(Command.START)) {
//                mainStateStorage.save(message.getChatId(), MainState.MENU);
//                return true;
//            }
//        }
//        return false;
//    }

    public boolean checkState(Message message) {
        return mainStateStorage.contains(message.getChatId());
    }

    private boolean setState(Message message) {
        if (!message.hasText()) {
            return false;
        }
        String text = message.getText();
        if (text.equals(Button.home) || text.equals(Command.MENU)) {
            mainStateStorage.save(message.getChatId(), MainState.MENU);
            return true;
        }
        if (text.equals(Button.myProfile) || text.equals(Command.PROFILE)) {
            mainStateStorage.save(message.getChatId(), MainState.PROFILE);
            return true;
        }
        if (text.equals(Button.myClothes) || text.equals(Command.CLOTHES)) {
            mainStateStorage.save(message.getChatId(), MainState.WARDROBE);
            return true;
        }
        if (text.equals(Button.review) || text.equals(Command.REVIEW)) {
            mainStateStorage.save(message.getChatId(), MainState.REVIEW);
            return true;
        }
//        if (text.equals(Button.search) || text.equals(Command.SEARCH)) {
//            mainStateStorage.save(message.getChatId(), MainState.SEARCH);
//            return true;
//        }
        return false;
    }
}
