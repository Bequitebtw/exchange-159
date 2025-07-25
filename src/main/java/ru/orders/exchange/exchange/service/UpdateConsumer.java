package ru.orders.exchange.exchange.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.orders.exchange.exchange.buttons.Button;
import ru.orders.exchange.exchange.commands.Command;
import ru.orders.exchange.exchange.model.State;
import ru.orders.exchange.exchange.storage.StatesStorage;
import ru.orders.exchange.exchange.repository.UserRepository;
import ru.orders.exchange.exchange.storage.UserStorage;

import java.util.Map;


@Service
@RequiredArgsConstructor
public class UpdateConsumer implements LongPollingSingleThreadUpdateConsumer {
    private final UserRepository userRepository;
    private final UserStorage userStorage;
    private final StatesStorage statesStorage;
    private final Map<String, StatesService> states;

    @Override
    @Transactional
    public void consume(Update update) {
        Message message = update.getMessage();
        if(message.hasText()){
            setStateAndCommand(message);
        }
        initializeUser(message);
        states.get(statesStorage.getUserState(message.getChatId()).toString()).doWork(message);
    }

    public void initializeUser(Message message) {
        if (!userStorage.contains(message.getChatId())) {
            if (!userRepository.existsById(message.getChatId())) {
                statesStorage.setState(message.getChatId(), State.REGISTER_QUESTIONNAIRE);
            }
        }
    }

    private void setStateAndCommand(Message message) {
        String text = message.getText();
        if (text.equals(Button.myProfile)) {
            message.setText(Command.PROFILE);
            return;
        }
        if (text.equals(Button.refillProfile)) {
            message.setText(Command.REFILL);
            statesStorage.setState(message.getChatId(), State.PROFILE_QUESTIONNAIRE);
            return;
        }
        if (text.equals(Button.startProfile) || text.equals(Button.stopProfile)) {
            message.setText(Command.STOP);
            return;
        }
        if (text.equals(Button.backToMenu) || text.equals(Command.MENU)) {
            message.setText(Command.MENU);
            statesStorage.setState(message.getChatId(), State.MAIN_MENU);
            return;
        }
        if (text.equals(Button.myClothes) || text.equals(Command.CLOTHES)) {
            message.setText(Command.CLOTHES);
            statesStorage.setState(message.getChatId(), State.CLOTHES);
        }
        if (text.equals(Button.review) || text.equals(Command.REVIEW)) {
            message.setText(Command.REVIEW);
            statesStorage.setState(message.getChatId(), State.REVIEW);
        }
    }
}
