package ru.orders.exchange.service.wardrobe;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.orders.exchange.buttons.Button;
import ru.orders.exchange.buttons.GenderEmoji;
import ru.orders.exchange.keyboard.*;
import ru.orders.exchange.model.Category;
import ru.orders.exchange.model.Gender;
import ru.orders.exchange.model.Item;
import ru.orders.exchange.model.User;
import ru.orders.exchange.repository.CategoryRepository;
import ru.orders.exchange.sender.ItemSender;
import ru.orders.exchange.sender.MessageSender;
import ru.orders.exchange.states.MainState;
import ru.orders.exchange.states.WardrobeState;
import ru.orders.exchange.steps.ItemStep;
import ru.orders.exchange.steps.ItemUpdateStep;
import ru.orders.exchange.storage.menu.MainStateStorage;
import ru.orders.exchange.storage.menu.WardrobeStateStorage;
import ru.orders.exchange.storage.wardrobe.ItemStepStorage;
import ru.orders.exchange.storage.wardrobe.ItemUpdateStepStorage;
import ru.orders.exchange.transactional.ItemTransactionalService;
import ru.orders.exchange.transactional.UserTransactionalService;
import ru.orders.exchange.utils.MessageValidator;
import ru.orders.exchange.utils.PhotoUtils;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class ItemService {
    private final PhotoUtils photoUtils;
    private final MessageSender messageUtils;
    private final MainStateStorage mainStateStorage;
    private final ItemStepStorage itemStepStorage;
    private final WardrobeStateStorage clothesStorage;
    private final ItemUpdateStepStorage itemUpdateStepStorage;
    private final CategoryRepository categoryRepository;
    private final ItemSender itemSender;
    private final ItemTransactionalService itemTransactionalService;
    private final UserTransactionalService userTransactionalService;
    private final ItemUpdateService itemUpdateService;
    private final MessageValidator messageValidator;

    public void addItem(Message message) {
        List<Item> items = itemTransactionalService.findAllByChatIdOrderByCountAsc(message.getChatId());
        if (items.size() == 5) {
            messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Вы добавили максимальное количество вещей", new ClothesKeyboard(items).getReplyKeyBoard());
            return;
        }
        if (items.isEmpty()) {
            Item item = new Item();
            item.setCount(1);
            item.setChatId(message.getChatId());
            clothesStorage.save(message.getChatId(), WardrobeState.FIRST);
            itemStepStorage.save(message.getChatId(), Pair.of(item, ItemStep.NAME));
            messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Название вашей вещи", CancelSingleKeyboard.getReplyKeyBoard());
            return;
        }

        createNewItem(findSmallestMissingPositiveCount(items), message);
    }

    public void createNewItem(Integer count, Message message) {
        Item item = new Item();
        item.setCount(count);
        item.setChatId(message.getChatId());
        if (count == 1) {
            clothesStorage.save(message.getChatId(), WardrobeState.FIRST);
        } else if (count == 2) {
            clothesStorage.save(message.getChatId(), WardrobeState.SECOND);
        } else if (count == 3) {
            clothesStorage.save(message.getChatId(), WardrobeState.THIRD);
        } else if (count == 4) {
            clothesStorage.save(message.getChatId(), WardrobeState.FOURTH);
        } else if (count == 5) {
            clothesStorage.save(message.getChatId(), WardrobeState.FIFTH);
        }
        itemStepStorage.save(message.getChatId(), Pair.of(item, ItemStep.NAME));
        messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Название вашей вещи", CancelSingleKeyboard.getReplyKeyBoard());

    }


    public void doWork(Message message, Integer count) {
        if (itemUpdateStepStorage.contains(message.getChatId())) {
            itemUpdateService.doWork(message, count);
            return;
        }
        if (itemTransactionalService.existsByChatIdAndCount(message.getChatId(), count)) {
            itemSender.sendItem(message, count);
            itemUpdateStepStorage.save(message.getChatId(), Pair.of(count, ItemUpdateStep.MAIN));
            return;
        }
        continueQuestionnaire(message, count);
    }

    public void continueQuestionnaire(Message message, Integer count) {
        Item item = itemStepStorage.getLeft(message.getChatId());
        if (message.hasText()) {
            if (message.getText().equals(Button.over)) {
                List<Item> items = itemTransactionalService.findAllByChatIdOrderByCountAsc(message.getChatId());
                itemStepStorage.remove(message.getChatId());
                clothesStorage.save(message.getChatId(), WardrobeState.MAIN);
                if (items.isEmpty()) {
                    messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "У вас пока нет вещей(", new ClothesKeyboard(items).getReplyKeyBoard());
                    return;
                }
                messageUtils.sendMessageWithKeyboardDown(message.getChatId(), itemSender.getWardrobe(message), new ClothesKeyboard(items).getReplyKeyBoard());
                return;
            }
        }
        switch (itemStepStorage.getRight(message.getChatId())) {
            case NAME -> {
                if (messageValidator.isValidText(message)) {
                    if (message.getText().length() > 40) {
                        messageUtils.sendMessageWithKeyboardDown(
                                message.getChatId(), "Название не должно превышать 45 символов, попробуйте сократить или перенести полное название в описание", CancelSingleKeyboard.getReplyKeyBoard());
                        return;
                    }
                    if (message.getText().length() < 2) {
                        messageUtils.sendMessageWithKeyboardDown(
                                message.getChatId(), "Слишком короткое название", CancelSingleKeyboard.getReplyKeyBoard());
                        return;
                    }
                    item.setName(message.getText());
                    itemStepStorage.save(message.getChatId(), Pair.of(item, ItemStep.CATEGORY));
                    messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Выберите категорию", CategoryKeyboard.getReplyKeyBoard());
                    return;
                }
                messageUtils.sendMessage(message.getChatId(), "недопустимое имя");
            }
            case CATEGORY -> {
                if (message.hasText()) {
                    String categoryName = message.getText();
                    Category category = categoryRepository.findByName(categoryName);
                    if (category != null) {
                        item.setCategory(category);
                        itemStepStorage.save(message.getChatId(), Pair.of(item, ItemStep.DESCRIPTION));
                        messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Расскажите немного о ней!", CancelSingleKeyboard.getReplyKeyBoard());
                    } else {
                        messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Категория не найдена, попробуйте еще раз", CategoryKeyboard.getReplyKeyBoard());
                    }
                } else {
                    messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Недопустимый формат, отправьте текстовое сообщение с названием категории", CategoryKeyboard.getReplyKeyBoard());
                }
            }
            case DESCRIPTION -> {
                if (messageValidator.isValidText(message)) {
                    if (message.getText().length() > 1000) {
                        messageUtils.sendMessage(message.getChatId(), "Слишком большое описание (максимум 1000 символов)");
                        return;
                    }
                    if (message.getText().length() < 25) {
                        messageUtils.sendMessage(message.getChatId(), "Слишком маленькое описание, попробуйте написать больше информации о вещи(бренд, размер, качество и т.д.)");
                        return;
                    }
                    item.setDescription(message.getText());
                    itemStepStorage.save(message.getChatId(), Pair.of(item, ItemStep.GENDER));
                    messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Для какого пола она предназначена?", GenderKeyboard.getReplyKeyBoard());
                    return;
                }
                messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Недопустимый формат, отправьте текстовое сообщение с описанием", CancelSingleKeyboard.getReplyKeyBoard());
            }
            case GENDER -> {
                if (messageValidator.isValidText(message)){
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
                        itemStepStorage.save(message.getChatId(), Pair.of(item, ItemStep.PRICE));
                        messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Какая цена у этой вещи?", CancelSingleKeyboard.getReplyKeyBoard());
                    } else {
                        messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Недопустимый пол)", GenderKeyboard.getReplyKeyBoard());
                    }
                }
                else {
                    messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Недопустимый формат, выберите пол из списка ниже", GenderKeyboard.getReplyKeyBoard());
                }
            }
            case PRICE -> {
                if (messageValidator.isValidText(message)) {
                    if (!messageValidator.hasNoDigits(message.getText())) {
                        int price;
                        try {
                            price = Integer.parseInt(message.getText());
                            if (price > 100000) {
                                messageUtils.sendMessageWithKeyboardDown(
                                        message.getChatId(), "Слишком дорого братан, никто не купит", CancelSingleKeyboard.getReplyKeyBoard());
                                return;

                            }
                            item.setPrice(price);
                            itemStepStorage.save(message.getChatId(), Pair.of(item, ItemStep.PHOTO));
                            messageUtils.sendMessageWithKeyboardDown(message.getChatId(), String.format("Отправь несколько фоток свей вещи (максимум %s)", Button.maxPhotoCount), CancelSingleKeyboard.getReplyKeyBoard());
                            return;
                        } catch (NumberFormatException e) {
                            messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Неправильный формат сообщения", CancelSingleKeyboard.getReplyKeyBoard());
                        }
                        return;
                    }
                    messageUtils.sendMessage(message.getChatId(), "Недопустимый формат, отправьте текстовое сообщение с ценой");
                    return;
                }
                messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Недопустимый формат, отправьте текстовое сообщение с ценой", CancelSingleKeyboard.getReplyKeyBoard());
            }
            case PHOTO -> {
                if (message.hasText()) {
                    if (message.getText().equals(Button.stayPhotos)) {
                        saveItemToDataBase(message, item);
                        setClotheState(count, message);
                        itemUpdateStepStorage.save(message.getChatId(), Pair.of(count, ItemUpdateStep.MAIN));
                        itemSender.sendItem(message, count);
                        return;
                    }
                }

                if (message.hasPhoto() && !message.hasText()) {
                    photoUtils.saveImageToItem(item, message);
                    messageUtils.sendMessageWithKeyboardDown(message.getChatId(), String.format("Фото %s/%s Добавлено", item.getImages().size(), Button.maxPhotoCount), PhotoKeyboard.getReplyKeyBoard());
                    if (item.getImages().size() == Button.maxPhotoCount) {
                        saveItemToDataBase(message, item);
                        itemSender.sendItem(message, item.getCount());
                        setClotheState(count, message);
                        itemUpdateStepStorage.save(message.getChatId(), Pair.of(count, ItemUpdateStep.MAIN));
                        return;
                    }
                    return;
                }
                messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Недопустимый формат, отправьте фото!", UpdatePhotoKeyboard.getReplyKeyBoard());
            }

        }
    }

    public void setClotheState(Integer count, Message message) {
        mainStateStorage.save(message.getChatId(), MainState.WARDROBE);
        itemUpdateStepStorage.save(message.getChatId(), Pair.of(count, ItemUpdateStep.MAIN));
        if (count == 1) {
            clothesStorage.save(message.getChatId(), WardrobeState.FIRST);
        } else if (count == 2) {
            clothesStorage.save(message.getChatId(), WardrobeState.SECOND);
        } else if (count == 3) {
            clothesStorage.save(message.getChatId(), WardrobeState.THIRD);
        } else if (count == 4) {
            clothesStorage.save(message.getChatId(), WardrobeState.FOURTH);
        } else if (count == 5) {
            clothesStorage.save(message.getChatId(), WardrobeState.FIFTH);
        }
    }

    public void saveItemToDataBase(Message message, Item item) {
        item.setChatId(message.getChatId());
        User user = userTransactionalService.findById(message.getChatId());
        item.setUser(user);
        itemTransactionalService.save(item);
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



