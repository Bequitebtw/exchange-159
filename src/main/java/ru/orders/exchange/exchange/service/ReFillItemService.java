package ru.orders.exchange.exchange.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.orders.exchange.exchange.buttons.Button;
import ru.orders.exchange.exchange.buttons.GenderEmoji;
import ru.orders.exchange.exchange.keyboard.BackSingleKeyBoard;
import ru.orders.exchange.exchange.keyboard.CategoryKeyboard;
import ru.orders.exchange.exchange.keyboard.GenderKeyBoard;
import ru.orders.exchange.exchange.keyboard.SingleKeyboard;
import ru.orders.exchange.exchange.model.Category;
import ru.orders.exchange.exchange.model.Gender;
import ru.orders.exchange.exchange.model.Item;
import ru.orders.exchange.exchange.repository.CategoryRepository;
import ru.orders.exchange.exchange.repository.ItemRepository;
import ru.orders.exchange.exchange.sender.ImageSender;
import ru.orders.exchange.exchange.sender.ItemSender;
import ru.orders.exchange.exchange.states.ItemState;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ReFillItemService {
    private final Map<Long, Map<Integer, ItemState>> refillItemStates = new HashMap<>();
    private final MessageUtils messageUtils;
    private final ItemRepository itemRepository;
    private final ItemSender itemSender;
    private final CategoryRepository categoryRepository;
    private final ImageSender imageSender;

    private void setState(Long chatId, Integer count, ItemState state) {
        refillItemStates.computeIfAbsent(chatId, k -> new HashMap<>()).put(count, state);
    }

    private ItemState getState(Long chatId, Integer count) {
        return Optional.ofNullable(refillItemStates.get(chatId))
                .map(states -> states.get(count))
                .orElse(ItemState.START);
    }

    private void resetState(Long chatId, Integer count) {
        setState(chatId, count, ItemState.START);
    }

    private void saveAndNotify(Message message, Item item, String successMessage, Integer count) {
        itemRepository.save(item);
        resetState(message.getChatId(), count);
        messageUtils.sendMessage(message.getChatId(), successMessage);
        itemSender.sendItem(message, count);
    }

    private void promptForInput(Message message, String prompt, ItemState nextState, Integer count) {
        switch (nextState) {
            case NAME, DESCRIPTION, PRICE -> messageUtils.sendMessageWithKeyboardDown(
                    message.getChatId(), prompt, BackSingleKeyBoard.getReplyKeyBoard());
            case CATEGORY -> messageUtils.sendMessageWithKeyboardDown(
                    message.getChatId(), prompt, CategoryKeyboard.getReplyKeyBoard());
            case GENDER -> messageUtils.sendMessageWithKeyboardDown(
                    message.getChatId(), prompt, GenderKeyBoard.getReplyKeyBoard());
            case PHOTO -> {
                messageUtils.sendMessageWithKeyboardDown(
                        message.getChatId(), "Замена photos 1/3", new SingleKeyboard("Оставить текущее").getReplyKeyBoard());
                imageSender.sendImage(message, count);
            }
            default -> messageUtils.sendMessage(message.getChatId(), "Неизвестная команда");
        }
        setState(message.getChatId(), count, nextState);
    }

    public void doWork(Message message, Integer count) {
        if (!message.hasText()) {
            return;
        }

        Long chatId = message.getChatId();
        ItemState currentState = getState(chatId, count);
        Item item = itemRepository.findByChatIdAndCount(chatId, count);

        if (currentState == ItemState.START) {
            handleInitialState(message, count);
            return;
        }

        switch (currentState) {
            case NAME -> {
                if (message.hasText() && message.getText().length() <= 50) {
                    item.setName(message.getText());
                    saveAndNotify(message, item, "Название успешно обновлено!", count);
                } else {
                    messageUtils.sendMessageWithKeyboardDown(
                            chatId,
                            message.hasText() ? "Имя не должно превышать 50 символов" : "Отправьте текст с названием",
                            BackSingleKeyBoard.getReplyKeyBoard());
                }
            }
            case CATEGORY -> {
                if (message.hasText()) {
                    Category category = categoryRepository.findByName(message.getText());
                    if (category != null) {
                        item.setCategory(category);
                        saveAndNotify(message, item, "Категория обновлена!", count);
                    } else {
                        messageUtils.sendMessageWithKeyboardDown(
                                chatId, "Категория не найдена", CategoryKeyboard.getReplyKeyBoard());
                    }
                } else {
                    messageUtils.sendMessageWithKeyboardDown(
                            chatId, "Отправьте текст с названием категории", CategoryKeyboard.getReplyKeyBoard());
                }
            }
            case DESCRIPTION -> {
                if (message.hasText() && message.getText().length() <= 500) {
                    item.setDescription(message.getText());
                    saveAndNotify(message, item, "Описание успешно обновлено!", count);
                } else {
                    messageUtils.sendMessageWithKeyboardDown(
                            chatId,
                            message.hasText() ? "Описание не более 500 символов" : "Отправьте текст с описанием",
                            BackSingleKeyBoard.getReplyKeyBoard());
                }
            }
            case GENDER -> {
                Gender gender = GenderEmoji.parse(message.getText());
                if (gender != null) {
                    item.setGender(gender);
                    saveAndNotify(message, item, "Пол успешно изменен!", count);
                } else {
                    messageUtils.sendMessageWithKeyboardDown(
                            chatId, "Недопустимый выбор пола", GenderKeyBoard.getReplyKeyBoard());
                }
            }
            case PRICE -> {
                try {
                    int price = Integer.parseInt(message.getText());
                    item.setPrice(price);
                    saveAndNotify(message, item, "Цена успешно обновлена!", count);
                } catch (NumberFormatException e) {
                    messageUtils.sendMessageWithKeyboardDown(
                            chatId, "Неправильный формат цены", BackSingleKeyBoard.getReplyKeyBoard());
                }
            }
        }
    }

    private void handleInitialState(Message message, Integer count) {
        String text = message.getText();
        Map<String, ItemState> buttonToState = Map.of(
                Button.changeName, ItemState.NAME,
                Button.changeDescription, ItemState.DESCRIPTION,
                Button.changeCategory, ItemState.CATEGORY,
                Button.changePhoto, ItemState.PHOTO,
                Button.changePrice, ItemState.PRICE,
                Button.changeGender, ItemState.GENDER
        );

        ItemState nextState = buttonToState.get(text);
        if (nextState != null) {
            String prompt = switch (nextState) {
                case NAME -> "Введите новое имя вещи";
                case DESCRIPTION -> "Введите новое описание";
                case CATEGORY -> "Выберите новую категорию";
                case PHOTO -> "Замена photos";
                case PRICE -> "Введите новую цену";
                case GENDER -> "Выберите гендер";
                default -> "Unknown";
            };
            promptForInput(message, prompt, nextState, count);
        } else {
            messageUtils.sendMessage(message.getChatId(), "Неизвестная команда");
        }
    }
}