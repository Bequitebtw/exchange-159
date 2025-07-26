package ru.orders.exchange.service.clothes;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.orders.exchange.buttons.Button;
import ru.orders.exchange.buttons.GenderEmoji;
import ru.orders.exchange.exception.UserNotFoundException;
import ru.orders.exchange.keyboard.*;
import ru.orders.exchange.model.*;
import ru.orders.exchange.repository.CategoryRepository;
import ru.orders.exchange.repository.ItemRepository;
import ru.orders.exchange.repository.UserRepository;
import ru.orders.exchange.sender.ImageSender;
import ru.orders.exchange.sender.ItemSender;
import ru.orders.exchange.states.ClotheState;
import ru.orders.exchange.states.ItemState;
import ru.orders.exchange.storage.state.ClothesStateStorage;
import ru.orders.exchange.storage.state.RefillItemStateStorage;
import ru.orders.exchange.storage.state.RefillPhotoStorage;
import ru.orders.exchange.storage.state.UserItemStorage;
import ru.orders.exchange.utils.MessageUtils;
import ru.orders.exchange.utils.PhotoUtils;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class ReFillItemService {
    //хранилища
    private final RefillItemStateStorage itemStateManager;
    private final RefillPhotoStorage refillPhotoStorage;
    private final UserItemStorage userItemStorage;
    //репозитории
    private final ItemRepository itemRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    //класс помощники
    private final ImageSender imageSender;
    private final ItemSender itemSender;
    private final MessageUtils messageUtils;
    private final PhotoUtils photoUtils;
    private final ClothesStateStorage clothesStateStorage;

    private void saveAndNotify(Message message, Item item, String successMessage, Integer count) {
        itemRepository.save(item);
        itemStateManager.resetState(message.getChatId(), count);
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
                Item item = itemRepository.findByChatIdAndCount(message.getChatId(), count);
                imageSender.sendImage(item.getImages().getFirst(), message.getChatId());
                refillPhotoStorage.addCurrentPhotos(message.getChatId(), item.getImages());
                messageUtils.sendMessageWithKeyboardDown(
                        message.getChatId(), "Замена фото 1/3", BackSingleKeyBoard.getReplyKeyBoard());
            }
            case DELETE -> messageUtils.sendMessageWithKeyboardDown(
                    message.getChatId(), prompt, DeleteKeyboard.getReplyKeyBoard());
            default -> messageUtils.sendMessage(message.getChatId(), "Неизвестная команда");
        }
        itemStateManager.setState(message.getChatId(), count, nextState);
    }

    @Transactional
    public void deleteItem(Long chatId, Integer count) {
        itemRepository.deleteByChatIdAndCount(chatId, count);
    }

    @Transactional
    public void doWork(Message message, Integer count) {
        if (message.hasText()) {
            if (message.getText().equals(Button.back)) {
                User user = userRepository.findById(message.getChatId()).orElseThrow(() -> new UserNotFoundException(message.getChatId()));
                itemStateManager.remove(message.getChatId());
                clothesStateStorage.save(message.getChatId(), ClotheState.CLOTHES);
                userItemStorage.clear(message.getChatId());
                List<Item> items = user.getItems();
                items.sort(Comparator.comparingInt(Item::getCount));
                messageUtils.sendMessageWithKeyboardDown(message.getChatId(), itemSender.getWardrobe(message), new ClothesKeyboard(items).getReplyKeyBoard());
                return;
            }
        }

        Long chatId = message.getChatId();
        ItemState currentState = itemStateManager.getState(chatId, count);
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
                            BackDoubleKeyboard.getReplyKeyBoard());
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
            case DELETE -> {
                if (message.hasText()) {
                    if (message.getText().equals(Button.no)) {
                        itemStateManager.clear(message.getChatId());
                        itemSender.sendItem(message, count);
                        messageUtils.sendMessageWithKeyboardDown(
                                chatId, "Ну и зачем,правильно, смотри какая она ахуенная)", ItemKeyBoard.getReplyKeyBoard());
                        return;
                    }

                    if (message.getText().equals(Button.yes)) {
                        clothesStateStorage.save(message.getChatId(), ClotheState.CLOTHES);
                        itemStateManager.remove(chatId);
                        userItemStorage.clear(message.getChatId());
                        deleteItem(message.getChatId(), count);
                        User user = userRepository.findById(message.getChatId()).orElseThrow(() -> new UserNotFoundException(message.getChatId()));
                        deleteItem(message.getChatId(), count);

                        messageUtils.sendMessageWithKeyboardDown(
                                chatId, "Вещь успешно удалена!", new ClothesKeyboard(user.getItems()).getReplyKeyBoard());
                    }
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
            case PHOTO -> {
                if (message.hasText()) {
                    if (message.getText().equals("Больше не хочу добавлять") && !refillPhotoStorage.getNewPhotos(message.getChatId()).isEmpty()) {
                        updateItemImages(item, refillPhotoStorage.getNewPhotos(message.getChatId()));
                        saveItemToDataBase(message, item);
                        itemStateManager.remove(message.getChatId());
                        itemSender.sendItem(message, item.getCount());
                        refillPhotoStorage.clear(message.getChatId());
                        return;
                    }
                }
                if (message.hasPhoto() && !message.hasText()) {
                    Image image = photoUtils.getImageFromMessage(message);
                    image.setItem(item);
                    refillPhotoStorage.addNewPhoto(message.getChatId(), image);
                    if (isFull(message, item)) {
                        return;
                    }
                    if (refillPhotoStorage.getOldPhotoSize(message.getChatId()) <= refillPhotoStorage.getCurrentPhotoSize(message.getChatId())) {
                        messageUtils.sendMessageWithKeyboardDown(
                                message.getChatId(), String.format("Хотите добавить еще фото?", (refillPhotoStorage.getCurrentPhotoSize(message.getChatId())) + 1), RefillPhotoKeyboard.getReplyKeyBoard());
                        return;
                    }
                    imageSender.sendImage(refillPhotoStorage.getOldImage(message.getChatId(), refillPhotoStorage.getCurrentPhotoSize(message.getChatId())), message.getChatId());
                    messageUtils.sendMessageWithKeyboardDown(
                            message.getChatId(), String.format("Замена фото %s/3", (refillPhotoStorage.getCurrentPhotoSize(message.getChatId())) + 1), RefillPhotoKeyboard.getReplyKeyBoard());
                    return;
                }
                if (refillPhotoStorage.contains(message.getChatId())) {
                    if (refillPhotoStorage.getCurrentPhotoSize(message.getChatId()) != 0) {
                        messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Недопустимый формат, отправьте фото!", RefillPhotoKeyboard.getReplyKeyBoard());
                    }
                    return;
                }
                messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Недопустимый формат, отправьте фото!", BackSingleKeyBoard.getReplyKeyBoard());
            }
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
        if (refillPhotoStorage.getNewPhotos(message.getChatId()).size() == 3) {
            updateItemImages(item, refillPhotoStorage.getNewPhotos(message.getChatId()));
            saveItemToDataBase(message, item);
            itemStateManager.remove(message.getChatId());
            itemSender.sendItem(message, item.getCount());
            refillPhotoStorage.clear(message.getChatId());
            return true;
        }
        return false;
    }

    public void saveItemToDataBase(Message message, Item item) {
        item.setChatId(message.getChatId());
        User user = userRepository.findById(message.getChatId()).get();
        item.setUser(user);
        itemRepository.save(item);
        System.out.println("Фото успешно сохранены!");
    }

    private void handleInitialState(Message message, Integer count) {
        String text = message.getText();
        Map<String, ItemState> buttonToState = Map.of(
                Button.changeName, ItemState.NAME,
                Button.changeDescription, ItemState.DESCRIPTION,
                Button.changeCategory, ItemState.CATEGORY,
                Button.changePhoto, ItemState.PHOTO,
                Button.changePrice, ItemState.PRICE,
                Button.changeGender, ItemState.GENDER,
                Button.delete, ItemState.DELETE
        );

        ItemState nextState = buttonToState.get(text);
        if (nextState != null) {
            String prompt = switch (nextState) {
                case NAME -> "Введите новое имя вещи";
                case DESCRIPTION -> "Введите новое описание";
                case CATEGORY -> "Выберите новую категорию";
                case PHOTO -> "Отправьте новое фото";
                case PRICE -> "Введите новую цену";
                case GENDER -> "Выберите гендер";
                case DELETE -> "Вы уверены что хотите удалить эту вещь?";
                default -> "Unknown";
            };
            promptForInput(message, prompt, nextState, count);
        } else {
            messageUtils.sendMessage(message.getChatId(), "Неизвестная команда");
        }
    }
}