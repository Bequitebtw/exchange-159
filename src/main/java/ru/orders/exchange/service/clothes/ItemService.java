package ru.orders.exchange.service.clothes;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.orders.exchange.buttons.Button;
import ru.orders.exchange.buttons.GenderEmoji;
import ru.orders.exchange.keyboard.*;
import ru.orders.exchange.model.*;
import ru.orders.exchange.repository.CategoryRepository;
import ru.orders.exchange.repository.ItemRepository;
import ru.orders.exchange.repository.UserRepository;
import ru.orders.exchange.sender.ItemSender;
import ru.orders.exchange.states.ClotheState;
import ru.orders.exchange.states.ItemState;
import ru.orders.exchange.storage.state.ClothesStateStorage;
import ru.orders.exchange.storage.state.ItemStateStorage;
import ru.orders.exchange.storage.state.MainStateStorage;
import ru.orders.exchange.storage.state.UserItemStorage;
import ru.orders.exchange.utils.MessageUtils;
import ru.orders.exchange.utils.PhotoUtils;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class ItemService {
    private final PhotoUtils photoUtils;

    private final ItemRepository itemRepository;
    private final MessageUtils messageUtils;
    private final MainStateStorage mainStateStorage;
    private final ItemStateStorage itemStorage;
    private final ClothesStateStorage clothesStorage;
    private final UserItemStorage userItemStorage;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ItemSender itemSender;
    private final ReFillItemService reFillItemService;

    public void addItem(Message message) {
        List<Item> items = itemRepository.findAllByChatIdOrderByCountAsc(message.getChatId());
        if (items.size() == 5) {
            messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Вы добавили максимальное количество вещей", new ClothesKeyboard(items).getReplyKeyBoard());
            return;
        }
        if (items.isEmpty()) {
            Item item = new Item();
            item.setCount(1);
            item.setChatId(message.getChatId());
            clothesStorage.save(message.getChatId(), ClotheState.FIRST);
            itemStorage.save(message.getChatId(), item, ItemState.NAME);
            messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Название вашей вещи", BackSingleKeyBoard.getReplyKeyBoard());
            return;
        }

        createNewItem(findSmallestMissingPositiveCount(items), message);
    }

    public void createNewItem(Integer count, Message message) {
        Item item = new Item();
        item.setCount(count);
        item.setChatId(message.getChatId());
        if (count == 1) {
            clothesStorage.save(message.getChatId(), ClotheState.FIRST);
        } else if (count == 2) {
            clothesStorage.save(message.getChatId(), ClotheState.SECOND);
        } else if (count == 3) {
            clothesStorage.save(message.getChatId(), ClotheState.THIRD);
        } else if (count == 4) {
            clothesStorage.save(message.getChatId(), ClotheState.FOURTH);
        } else if (count == 5) {
            clothesStorage.save(message.getChatId(), ClotheState.FIFTH);
        }
        itemStorage.save(message.getChatId(), item, ItemState.NAME);
        messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Название вашей вещи", BackSingleKeyBoard.getReplyKeyBoard());

    }


    @Transactional
    public void doWork(Message message, Integer count) {
        if (userItemStorage.contains(message.getChatId())) {
            reFillItemService.doWork(message, count);
            return;
        }
        if (itemRepository.existsByChatIdAndCount(message.getChatId(), count)) {
            itemSender.sendItem(message, count);
            userItemStorage.setState(message.getChatId());
            return;
        }
        continueQuestionnaire(message, count);
    }

    @Transactional
    public void continueQuestionnaire(Message message, Integer count) {
        Item item = itemStorage.getItemByIdAndCount(message.getChatId(), count);
        switch (itemStorage.getItemStateByIdAndItem(message.getChatId(), item)) {
            case NAME -> {
                item.setName(message.getText());
                itemStorage.save(message.getChatId(), item, ItemState.CATEGORY);
                messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Выберите категорию", CategoryKeyboard.getReplyKeyBoard());
            }
            case CATEGORY -> {
                if (message.hasText()) {
                    String categoryName = message.getText();
                    Category category = categoryRepository.findByName(categoryName);
                    if (category != null) {
                        item.setCategory(category);
                        itemStorage.save(message.getChatId(), item, ItemState.DESCRIPTION);
                        messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Расскажите немного о ней!", BackSingleKeyBoard.getReplyKeyBoard());
                    } else {
                        messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Категория не найдена, попробуйте еще раз", CategoryKeyboard.getReplyKeyBoard());
                    }
                } else {
                    messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Недопустимый формат, отправьте текстовое сообщение с названием категории", CategoryKeyboard.getReplyKeyBoard());
                }
            }
            case DESCRIPTION -> {
                item.setDescription(message.getText());
                itemStorage.save(message.getChatId(), item, ItemState.GENDER);
                messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Для какого пола она предназначена?", GenderKeyBoard.getReplyKeyBoard());
            }
            case GENDER -> {
                if (message.getText().equals(GenderEmoji.man) ||
                        message.getText().equals(GenderEmoji.girl) ||
                        message.getText().equals(GenderEmoji.unknown)) {
                    if (message.getText().equals(GenderEmoji.man)) {
                        item.setGender(Gender.MALE);
                    }
                    if (message.getText().equals(GenderEmoji.girl)) {
                        item.setGender(Gender.FEMALE);
                    }
                    if (message.getText().equals(GenderEmoji.unknown)) {
                        item.setGender(Gender.UNISEX);
                    }
                    itemStorage.save(message.getChatId(), item, ItemState.PRICE);
                    messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Какая цена у этой вещи?", BackSingleKeyBoard.getReplyKeyBoard());
                } else {
                    messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Недопустимый пол)", GenderKeyBoard.getReplyKeyBoard());
                }
            }
            case PRICE -> {
                try {
                    Integer price = Integer.parseInt(message.getText());
                    item.setPrice(price);
                    itemStorage.save(message.getChatId(), item, ItemState.PHOTO);
                    messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Отправьте фото вашей вещи(максимум 3)", BackSingleKeyBoard.getReplyKeyBoard());
                } catch (NumberFormatException e) {
                    messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Неправильный формат сообщения", BackSingleKeyBoard.getReplyKeyBoard());
                }
            }
            case PHOTO -> {
                if (message.hasText()) {
                    if (message.getText().equals(Button.stayPhotos)) {
                        saveItemToDataBase(message, item);
                        setClotheState(count, message);
                        itemSender.sendItem(message, count);
                        return;
                    }
                }
                if (message.hasPhoto() && !message.hasText()) {
                    photoUtils.saveImageToItem(item, message);
                    messageUtils.sendMessageWithKeyboardDown(message.getChatId(), String.format("Фото %s/3 Добавлено", item.getImages().size()), PhotoKeyboard.getReplyKeyBoard());
                    if (item.getImages().size() == 3) {
                        saveItemToDataBase(message, item);
                        itemSender.sendItem(message, item.getCount());
                        setClotheState(count, message);
                        return;
                    }
                    return;
                }
                messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Недопустимый формат, отправьте фото!", BackSingleKeyBoard.getReplyKeyBoard());
            }

        }
    }

    public void setClotheState(Integer count, Message message) {
        mainStateStorage.save(message.getChatId(), State.CLOTHES);
        userItemStorage.setState(message.getChatId());
        if (count == 1) {
            clothesStorage.save(message.getChatId(), ClotheState.FIRST);
        } else if (count == 2) {
            clothesStorage.save(message.getChatId(), ClotheState.SECOND);
        } else if (count == 3) {
            clothesStorage.save(message.getChatId(), ClotheState.THIRD);
        } else if (count == 4) {
            clothesStorage.save(message.getChatId(), ClotheState.FOURTH);
        } else if (count == 5) {
            clothesStorage.save(message.getChatId(), ClotheState.FIFTH);
        }
    }

    @Transactional
    public void saveItemToDataBase(Message message, Item item) {
        item.setChatId(message.getChatId());
        User user = userRepository.findById(message.getChatId()).get();
        item.setUser(user);
        itemRepository.save(item);
        System.out.println("Фото успешно сохранены!");
    }

    public int findSmallestMissingPositiveCount(List<Item> items) {
        Set<Integer> existingCounts = items.stream()
                .map(Item::getCount)
                .filter(Objects::nonNull)
                .filter(count -> count > 0)
                .collect(Collectors.toSet());

        int smallestMissing = 1;
        while (existingCounts.contains(smallestMissing)) {
            smallestMissing++;
        }
        return smallestMissing;
    }


}



