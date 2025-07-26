package ru.orders.exchange.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.orders.exchange.keyboard.ClothesKeyboard;
import ru.orders.exchange.model.Item;
import ru.orders.exchange.repository.ItemRepository;
import ru.orders.exchange.sender.ItemSender;
import ru.orders.exchange.utils.MessageUtils;
import ru.orders.exchange.service.clothes.ItemService;
import ru.orders.exchange.states.ClotheState;
import ru.orders.exchange.storage.state.ClothesStateStorage;

import java.util.List;


@Service(StateService.CLOTHES)
@RequiredArgsConstructor
public class ClothesService implements StateService {
    private final MessageUtils messageUtils;
    private final ItemRepository itemRepository;
    private final ItemService itemService;
    private final ClothesStateStorage clothesStorage;
    private final ItemSender itemSender;

    @Override
    public void doWork(Message message) {
        setState(message);
    }

    private void setState(Message message) {
        ClotheState state = clothesStorage.getUserState(message.getChatId());
        if (!clothesStorage.containsKey(message.getChatId())) {
            clothesStorage.save(message.getChatId(), ClotheState.CLOTHES);
            List<Item> items = itemRepository.findAllByChatIdOrderByCountAsc(message.getChatId());
            if (items.isEmpty()) {
                messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "У вас пока нет вещей(", new ClothesKeyboard(items).getReplyKeyBoard());
            } else {
                messageUtils.sendMessageWithKeyboardDown(message.getChatId(), itemSender.getWardrobe(message), new ClothesKeyboard(items).getReplyKeyBoard());
            }
            return;
        }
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
                return;
            }
        }
        if (message.hasText()) {
            String text = message.getText();
            if (text.equals("1") || state == ClotheState.FIRST) {
                clothesStorage.save(message.getChatId(), ClotheState.FIRST);
                itemService.doWork(message, 1);
                return;
            }
            if (text.equals("2") || state == ClotheState.SECOND) {
                clothesStorage.save(message.getChatId(), ClotheState.SECOND);
                itemService.doWork(message, 2);
                return;
            }
            if ((text.equals("3")) || state == ClotheState.THIRD){
                clothesStorage.save(message.getChatId(), ClotheState.THIRD);
                itemService.doWork(message, 3);
                return;
            }
            if (text.equals("4") || state == ClotheState.FOURTH) {
                clothesStorage.save(message.getChatId(), ClotheState.FOURTH);
                itemService.doWork(message, 4);
                return;
            }
            if (text.equals("5") || state == ClotheState.FIFTH) {
                clothesStorage.save(message.getChatId(), ClotheState.FIFTH);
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


