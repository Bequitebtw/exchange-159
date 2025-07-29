package ru.orders.exchange.service.menu;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.orders.exchange.keyboard.ClothesKeyboard;
import ru.orders.exchange.model.Item;
import ru.orders.exchange.sender.ItemSender;
import ru.orders.exchange.sender.MessageSender;
import ru.orders.exchange.service.wardrobe.ItemService;
import ru.orders.exchange.states.WardrobeState;
import ru.orders.exchange.storage.menu.WardrobeStateStorage;
import ru.orders.exchange.transactional.ItemTransactionalService;

import java.util.List;


@Service(StateService.WARDROBE)
@RequiredArgsConstructor
public class WardrobeService implements StateService {
    private final MessageSender messageUtils;
    private final ItemService itemService;
    private final WardrobeStateStorage wardrobeStateStorage;
    private final ItemSender itemSender;
    private final ItemTransactionalService itemTransactionalService;

    @Override
    public void doWork(Message message) {
        setState(message);
    }

    private void setState(Message message) {
        WardrobeState state = wardrobeStateStorage.get(message.getChatId());
        if (!wardrobeStateStorage.contains(message.getChatId())) {
            wardrobeStateStorage.save(message.getChatId(), WardrobeState.MAIN);
            List<Item> items = itemTransactionalService.findAllByChatIdOrderByCountAsc(message.getChatId());
            if (items.isEmpty()) {
                messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "У вас пока нет вещей(", new ClothesKeyboard(items).getReplyKeyBoard());
            } else {
                messageUtils.sendMessageWithKeyboardDown(message.getChatId(), itemSender.getWardrobe(message), new ClothesKeyboard(items).getReplyKeyBoard());
            }
            return;
        }
        if (!message.hasText()) {
            if (state == WardrobeState.FIRST) {
                itemService.doWork(message, 1);
                return;
            }
            if (state == WardrobeState.SECOND) {
                itemService.doWork(message, 2);
                return;
            }
            if (state == WardrobeState.THIRD) {
                itemService.doWork(message, 3);
                return;
            }
            if (state == WardrobeState.FOURTH) {
                itemService.doWork(message, 4);
                return;
            }
            if (state == WardrobeState.FIFTH) {
                itemService.doWork(message, 5);
                return;
            }
        }
        if (message.hasText()) {
            String text = message.getText();
            if (text.equals("1") || state == WardrobeState.FIRST) {
                wardrobeStateStorage.save(message.getChatId(), WardrobeState.FIRST);
                itemService.doWork(message, 1);
                return;
            }
            if (text.equals("2") || state == WardrobeState.SECOND) {
                wardrobeStateStorage.save(message.getChatId(), WardrobeState.SECOND);
                itemService.doWork(message, 2);
                return;
            }
            if ((text.equals("3")) || state == WardrobeState.THIRD) {
                wardrobeStateStorage.save(message.getChatId(), WardrobeState.THIRD);
                itemService.doWork(message, 3);
                return;
            }
            if (text.equals("4") || state == WardrobeState.FOURTH) {
                wardrobeStateStorage.save(message.getChatId(), WardrobeState.FOURTH);
                itemService.doWork(message, 4);
                return;
            }
            if (text.equals("5") || state == WardrobeState.FIFTH) {
                wardrobeStateStorage.save(message.getChatId(), WardrobeState.FIFTH);
                itemService.doWork(message, 5);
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


