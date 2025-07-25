package ru.orders.exchange.exchange.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.orders.exchange.exchange.commands.Command;
import ru.orders.exchange.exchange.keyboard.ClothesKeyboard;
import ru.orders.exchange.exchange.model.Item;
import ru.orders.exchange.exchange.sender.ItemSender;
import ru.orders.exchange.exchange.states.ClotheState;
import ru.orders.exchange.exchange.storage.ClothesStorage;
import ru.orders.exchange.exchange.repository.ItemRepository;
import ru.orders.exchange.exchange.sender.ImageSender;

import java.util.List;


@Service(StatesService.CLOTHES)
@RequiredArgsConstructor
public class ClothesService implements StatesService {
    private final MessageUtils messageUtils;
    private final ItemRepository itemRepository;
    private final ItemService itemService;
    private final ClothesStorage clothesStorage;
    private final ItemSender itemSender;

    @Override
    public void doWork(Message message) {
        setState(message);
    }

    private void setState(Message message) {
        String text = message.getText();
        ClotheState state = clothesStorage.getUserState(message.getChatId());
        if (!message.hasText()) {
            if (state == ClotheState.FIRST) {
                itemService.doWork(message, 1);
                return;
            }
            if (state == ClotheState.SECOND) {
                itemService.doWork(message, 2);
                return;
            }
            if (state == ClotheState.THIRD) {
                itemService.doWork(message, 3);
                return;
            }
            if (state == ClotheState.FOURTH) {
                itemService.doWork(message, 4);
                return;
            }
            if (state == ClotheState.FIFTH) {
                itemService.doWork(message, 5);
            }
        }
        if (message.hasText()) {
            if (text.equals("1") || state == ClotheState.FIRST) {
                clothesStorage.setState(message.getChatId(), ClotheState.FIRST);
                itemService.doWork(message, 1);
                return;
            }
            if (text.equals("2") || state == ClotheState.SECOND) {
                clothesStorage.setState(message.getChatId(), ClotheState.SECOND);
                itemService.doWork(message, 2);
                return;
            }
            if (text.equals("3") || state == ClotheState.THIRD) {
                clothesStorage.setState(message.getChatId(), ClotheState.THIRD);
                itemService.doWork(message, 3);
                return;
            }
            if (text.equals("4") || state == ClotheState.FOURTH) {
                clothesStorage.setState(message.getChatId(), ClotheState.FOURTH);
                itemService.doWork(message, 4);
                return;
            }
            if (text.equals("5") || state == ClotheState.FIFTH) {
                clothesStorage.setState(message.getChatId(), ClotheState.FIFTH);
                itemService.doWork(message, 5);
                return;
            }
            if (text.equals(Command.CLOTHES)) {
                List<Item> items = itemRepository.findAllByChatIdOrderByCountAsc(message.getChatId());
                if (items.isEmpty()) {
                    messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "У вас пока нет вещей(", new ClothesKeyboard(items).getReplyKeyBoard());
                } else {
                    messageUtils.sendMessageWithKeyboardDown(message.getChatId(), itemSender.getWardrobe(message), new ClothesKeyboard(items).getReplyKeyBoard());
                }
                return;
            }
            if (text.equals("➕")) {
                itemService.addItem(message);
                return;
            }
            messageUtils.sendMessage(message.getChatId(), "Я тебя не понимаю");
        }
    }

}


