package ru.orders.exchange.service.wardrobe;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.orders.exchange.buttons.Button;
import ru.orders.exchange.buttons.GenderEmoji;
import ru.orders.exchange.buttons.Hint;
import ru.orders.exchange.keyboard.*;
import ru.orders.exchange.model.*;
import ru.orders.exchange.sender.ImageSender;
import ru.orders.exchange.sender.ItemSender;
import ru.orders.exchange.sender.MessageSender;
import ru.orders.exchange.states.WardrobeState;
import ru.orders.exchange.steps.ItemCreationStep;
import ru.orders.exchange.steps.ItemUpdateStep;
import ru.orders.exchange.storage.menu.WardrobeStateStorage;
import ru.orders.exchange.storage.wardrobe.ItemCreateStepStorage;
import ru.orders.exchange.storage.wardrobe.ItemUpdateStepStorage;
import ru.orders.exchange.storage.wardrobe.PhotoUpdateStorage;
import ru.orders.exchange.transactional.CategoryTransactionalService;
import ru.orders.exchange.transactional.ItemTransactionalService;
import ru.orders.exchange.transactional.UserTransactionalService;
import ru.orders.exchange.utils.MessageValidator;
import ru.orders.exchange.utils.PhotoUtils;

import java.util.*;

@Component
@RequiredArgsConstructor
public class ItemUpdateService {
    //хранилища
    private final ItemCreateStepStorage itemCreateStepStorage;
    private final ItemUpdateStepStorage itemUpdateStepStorage;
    private final PhotoUpdateStorage photoUpdateStorage;
    //репозитории
    private final ItemTransactionalService itemTransactionalService;
    private final UserTransactionalService userTransactionalService;
    private final CategoryTransactionalService categoryTransactionalService;
    //класс помощники
    private final WardrobeStateStorage wardrobeStateStorage;
    private final ImageSender imageSender;
    private final ItemSender itemSender;
    private final MessageSender messageUtils;
    private final PhotoUtils photoUtils;
    private final MessageValidator messageValidator;

    private void saveAndNotify(Message message, Item item, String successMessage, Integer count) {
        itemTransactionalService.save(item);
        itemCreateStepStorage.save(message.getChatId(), Pair.of(count, ItemCreationStep.MAIN));
        messageUtils.sendMessage(message.getChatId(), successMessage);
        itemSender.sendItem(message, count);
    }

    private void promptForInput(Message message, String prompt, ItemUpdateStep currentState, Integer count) {
        switch (currentState) {
            case NAME, DESCRIPTION, PRICE -> messageUtils.sendMessageWithKeyboardDown(
                    message.getChatId(), prompt, CancelSingleKeyboard.getReplyKeyBoard());
            case CATEGORY -> messageUtils.sendMessageWithKeyboardDown(
                    message.getChatId(), prompt, CategoryKeyboard.getReplyKeyBoard());
            case GENDER -> messageUtils.sendMessageWithKeyboardDown(
                    message.getChatId(), prompt, GenderKeyboard.getReplyKeyBoard());
            case DELETE -> messageUtils.sendMessageWithKeyboardDown(
                    message.getChatId(), prompt, DeleteKeyboard.getReplyKeyBoard());
            case PHOTO -> {
                Item item = itemTransactionalService.findByChatIdAndCount(message.getChatId(), count);
                photoUpdateStorage.addCurrentPhotos(message.getChatId(), item.getImages());
                messageUtils.sendMessageWithKeyboardDown(
                        message.getChatId(), String.format("Отправьте новые фото на замену предыдущим", Button.maxPhotoCount), CancelSingleKeyboard.getReplyKeyBoard());
            }
            default -> messageUtils.sendMessage(message.getChatId(), "Неизвестная команда");
        }
    }

    public void doWork(Message message, Integer count) {
        if (message.hasText()) {
            if (message.getText().equals("/edit")) {
                messageUtils.sendMessageWithKeyboardDown(message.getChatId(), Hint.itemHint, ItemUpdateKeyboard.getReplyKeyBoard());
                return;
            }
            if (message.getText().equals(Button.over)) {
                itemUpdateStepStorage.save(message.getChatId(), Pair.of(count, ItemUpdateStep.MAIN));
                itemSender.sendItem(message, count);
                photoUpdateStorage.remove(message.getChatId());
                return;
            }
            //Назад из вещи
            if (message.getText().equals(Button.back)) {
                itemUpdateStepStorage.remove(message.getChatId());
                wardrobeStateStorage.save(message.getChatId(), WardrobeState.MAIN);
                List<Item> items = itemTransactionalService.findAllByChatIdOrderByCountAsc(message.getChatId());
                messageUtils.sendMessageWithKeyboardDown(message.getChatId(), itemSender.getWardrobe(message), new ClothesKeyboard(items).getReplyKeyBoard());
                return;
            }
            if (itemUpdateStepStorage.getRight(message.getChatId()) == ItemUpdateStep.MAIN) {
                handleInitialState(message, count);
                return;
            }
        }
        Long chatId = message.getChatId();
        ItemUpdateStep currentState = itemUpdateStepStorage.getRight(message.getChatId());

        Item item = itemTransactionalService.findByChatIdAndCount(message.getChatId(), count);


        switch (currentState) {
            case NAME -> {
                if (messageValidator.isValidText(message)) {
                    int length = message.getText().length();
                    if (length > 40) {
                        messageUtils.sendMessageWithKeyboardDown(
                                chatId, "Название не должно превышать 45 символов, попробуйте сократить или перенести полное название в описание", HomeDoubleKeyboard.getReplyKeyBoard());
                        return;
                    }
                    if (length < 2) {
                        messageUtils.sendMessageWithKeyboardDown(
                                chatId, "Слишком короткое название", HomeDoubleKeyboard.getReplyKeyBoard());
                        return;
                    }
                    item.setName(message.getText());
                    saveAndNotify(message, item, "Название успешно обновлено!", count);
                    itemUpdateStepStorage.save(message.getChatId(), Pair.of(count, ItemUpdateStep.MAIN));
                } else {
                    messageUtils.sendMessageWithKeyboardDown(
                            chatId,
                            "Неверный формат названия",
                            HomeDoubleKeyboard.getReplyKeyBoard());
                }
            }
            case CATEGORY -> {
                if (message.hasText()) {
                    Category category = categoryTransactionalService.findByName(message.getText());
                    if (category != null) {
                        item.setCategory(category);
                        itemUpdateStepStorage.save(message.getChatId(), Pair.of(count, ItemUpdateStep.MAIN));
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
                    itemUpdateStepStorage.save(message.getChatId(), Pair.of(count, ItemUpdateStep.MAIN));
                    saveAndNotify(message, item, "Описание успешно обновлено!", count);
                } else {
                    messageUtils.sendMessageWithKeyboardDown(
                            chatId,
                            "Неверный формат описания",
                            HomeDoubleKeyboard.getReplyKeyBoard());
                }
            }
            case GENDER -> {
                Gender gender = GenderEmoji.parse(message.getText());
                if (gender != null) {
                    item.setGender(gender);
                    itemUpdateStepStorage.save(message.getChatId(), Pair.of(count, ItemUpdateStep.MAIN));
                    saveAndNotify(message, item, "Пол успешно изменен!", count);
                } else {
                    messageUtils.sendMessageWithKeyboardDown(
                            chatId, "Недопустимый выбор пола", GenderKeyboard.getReplyKeyBoard());
                }
            }
            case PRICE -> {
                if (messageValidator.isValidText(message)) {
                    if (!messageValidator.hasNoDigits(message.getText())) {
                        int price = 0;
                        try {
                            price = Integer.parseInt(message.getText());
                        } catch (NumberFormatException e) {
                            messageUtils.sendMessageWithKeyboardDown(
                                    chatId, "Неправильный формат цены", HomeSingleKeyboard.getReplyKeyBoard());
                        }
                        if (price > 100000) {
                            messageUtils.sendMessageWithKeyboardDown(
                                    chatId, "Слишком дорого братан, никто не купит", HomeSingleKeyboard.getReplyKeyBoard());
                            return;

                        }
                        item.setPrice(price);
                        saveAndNotify(message, item, "Цена успешно обновлена!", count);
                        itemUpdateStepStorage.save(message.getChatId(), Pair.of(count, ItemUpdateStep.MAIN));
                        return;
                    }
                }
                messageUtils.sendMessage(message.getChatId(), "Неправильный формат сообщения");
            }
            case PHOTO -> {
                if (message.hasText()) {
                    if (message.getText().equals("Оставить текущие") && !photoUpdateStorage.getNewPhotos(message.getChatId()).isEmpty()) {
                        updateItemImages(item, photoUpdateStorage.getNewPhotos(message.getChatId()));
                        saveItemToDataBase(message, item);
                        itemUpdateStepStorage.save(message.getChatId(), Pair.of(count, ItemUpdateStep.MAIN));
                        itemSender.sendItem(message, item.getCount());
                        return;
                    }
                }
                if (message.hasPhoto() && !message.hasText()) {
//                    messageUtils.sendMessage(message.getChatId(), "Фото успешно обновлено!");
                    messageUtils.sendMessageWithKeyboardDown(
                            message.getChatId(), String.format("Фото %s/%s Добавлено", (photoUpdateStorage.getCurrentPhotoSize(message.getChatId())) + 1, Button.maxPhotoCount), UpdatePhotoKeyboard.getReplyKeyBoard());
                    Image image = photoUtils.getImageFromMessage(message);
                    image.setItem(item);
                    photoUpdateStorage.addNewPhoto(message.getChatId(), image);
                    if (isFull(message, item)) {
                        return;
                    }
//                    if (photoUpdateStorage.getOldPhotoSize(message.getChatId()) <= photoUpdateStorage.getCurrentPhotoSize(message.getChatId())) {
//                        messageUtils.sendMessageWithKeyboardDown(
//                                message.getChatId(), String.format("Хотите добавить еще фото?", (photoUpdateStorage.getCurrentPhotoSize(message.getChatId())) + 1), UpdatePhotoKeyboard.getReplyKeyBoard());
//                        return;
//                    }
                    return;
                }
                if (photoUpdateStorage.contains(message.getChatId())) {
                    if (photoUpdateStorage.getCurrentPhotoSize(message.getChatId()) != 0) {
                        messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Недопустимый формат, отправьте фото!", UpdatePhotoKeyboard.getReplyKeyBoard());
                    }
                    return;
                }
                messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Недопустимый формат, отправьте фото!", UpdatePhotoKeyboard.getReplyKeyBoard());
            }
            case DELETE -> {
                if (message.hasText()) {
                    if (message.getText().equals(Button.yes)) {
                        itemUpdateStepStorage.remove(message.getChatId());
                        wardrobeStateStorage.save(message.getChatId(), WardrobeState.MAIN);
                        itemTransactionalService.deleteByChatIdAndCount(message.getChatId(), count);
                        List<Item> items = itemTransactionalService.findAllByChatIdOrderByCountAsc(message.getChatId());
                        renumberItemsAndSave(items);
                        if (items.isEmpty()) {
                            messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "У вас пока нет вещей(", new ClothesKeyboard(items).getReplyKeyBoard());
                            return;
                        }
                        messageUtils.sendMessageWithKeyboardDown(message.getChatId(), itemSender.getWardrobe(message), new ClothesKeyboard(items).getReplyKeyBoard());
                    }
                    if (message.getText().equals(Button.no)) {
                        itemUpdateStepStorage.save(message.getChatId(), Pair.of(count, ItemUpdateStep.MAIN));
                        itemSender.sendItem(message, count);
                    }
                } else {
                    messageUtils.sendMessageWithKeyboardDown(
                            chatId, "Неверный формат ответа", DeleteKeyboard.getReplyKeyBoard());
                }

            }
        }
    }

    public void renumberItemsAndSave(List<Item> items) {
        List<Item> mutableItems = new ArrayList<>(items); // копия mutable
        mutableItems.sort(Comparator.comparingInt(Item::getCount)); // теперь сортируем
        for (int i = 0; i < mutableItems.size(); i++) {
            mutableItems.get(i).setCount(i + 1);
            itemTransactionalService.save(mutableItems.get(i));
        }
    }

    public void updateItemImages(Item item, List<Image> newImages) {
        item.getImages().clear();
        for (Image img : newImages) {
            img.setItem(item);
            item.getImages().add(img);
        }
    }

    public boolean isFull(Message message, Item item) {
        if (photoUpdateStorage.getNewPhotos(message.getChatId()).size() == Button.maxPhotoCount) {
            updateItemImages(item, photoUpdateStorage.getNewPhotos(message.getChatId()));
            saveItemToDataBase(message, item);
            itemUpdateStepStorage.save(message.getChatId(), Pair.of(item.getCount(), ItemUpdateStep.MAIN));
            itemSender.sendItem(message, item.getCount());
            photoUpdateStorage.remove(message.getChatId());
            return true;
        }
        return false;
    }

    public void saveItemToDataBase(Message message, Item item) {
        item.setChatId(message.getChatId());
        User user = userTransactionalService.findById(message.getChatId());
        item.setUser(user);
        itemTransactionalService.save(item);
        System.out.println("Фото успешно сохранены!");
    }

    private void handleInitialState(Message message, Integer count) {
        String text = message.getText();
        Map<String, ItemUpdateStep> buttonToState = Map.of(
                Button.changeName, ItemUpdateStep.NAME,
                Button.changeDescription, ItemUpdateStep.DESCRIPTION,
                Button.changeCategory, ItemUpdateStep.CATEGORY,
                Button.changePhoto, ItemUpdateStep.PHOTO,
                Button.changePrice, ItemUpdateStep.PRICE,
                Button.changeGender, ItemUpdateStep.GENDER,
                Button.delete, ItemUpdateStep.DELETE
        );

        ItemUpdateStep currentStep = buttonToState.get(text);
        if (currentStep != null) {
            String prompt = switch (currentStep) {
                case NAME -> "Введите новое имя вещи";
                case DESCRIPTION -> "Расскажите немного о ней(бренд,качество,размер)";
                case CATEGORY -> "Выберите новую категорию";
                case PHOTO -> "Отправьте новое фото";
                case PRICE -> "Введите новую цену";
                case GENDER -> "Выберите гендер";
                case DELETE -> "Вы уверены что хотите удалить вещь?";
                default -> "Unknown";
            };
            itemUpdateStepStorage.save(message.getChatId(), Pair.of(count, currentStep));
            promptForInput(message, prompt, currentStep, count);
        } else {
            messageUtils.sendMessage(message.getChatId(), "Неизвестная команда");
        }
    }
}