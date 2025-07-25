package ru.orders.exchange.exchange.commands;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.orders.exchange.exchange.exception.UserNotFoundException;
import ru.orders.exchange.exchange.keyboard.ItemKeyBoard;
import ru.orders.exchange.exchange.model.Item;
import ru.orders.exchange.exchange.model.User;
import ru.orders.exchange.exchange.repository.ItemRepository;
import ru.orders.exchange.exchange.repository.UserRepository;
import ru.orders.exchange.exchange.service.MessageUtils;

import java.util.List;

@Service(Command.CLOTHES)
@RequiredArgsConstructor
@Transactional
public class ItemCommands implements Command {
    private final MessageUtils messageUtils;
    private final ItemRepository itemRepository;
    private final UserRepository userRepository;

    @Override
    public void execute(Message message) {
        sendItems(message);
    }

    public void sendItems(Message message) {
        User user = userRepository.findById(message.getChatId()).orElseThrow(() -> new UserNotFoundException(message.getChatId()));
        List<Item> items = itemRepository.findAllByChatIdOrderByCountAsc(message.getChatId());
        if (items.isEmpty()) {
            messageUtils.sendMessageWithKeyboardDown(
                    message.getChatId(),
                    "Вы пока что не добавили ни одной вещи!",
                    ItemKeyBoard.getReplyKeyBoard()
            );
        } else {
            StringBuilder stringBuilder = new StringBuilder();
            for (Item item : items) {

            }
        }

    }

}
