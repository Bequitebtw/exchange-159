package ru.orders.exchange.commands;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.orders.exchange.exception.UserNotFoundException;
import ru.orders.exchange.keyboard.ItemUpdateKeyboard;
import ru.orders.exchange.model.Item;
import ru.orders.exchange.model.User;
import ru.orders.exchange.repository.ItemRepository;
import ru.orders.exchange.repository.UserRepository;
import ru.orders.exchange.sender.MessageSender;

import java.util.List;

@Service(Command.CLOTHES)
@RequiredArgsConstructor
@Transactional
public class ItemCommand implements Command {
    private final MessageSender messageUtils;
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
                    ItemUpdateKeyboard.getReplyKeyBoard()
            );
        } else {
            StringBuilder stringBuilder = new StringBuilder();
            for (Item item : items) {

            }
        }

    }

}
