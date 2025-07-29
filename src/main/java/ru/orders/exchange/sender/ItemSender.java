package ru.orders.exchange.sender;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMediaGroup;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.media.InputMedia;
import org.telegram.telegrambots.meta.api.objects.media.InputMediaPhoto;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import ru.orders.exchange.buttons.CategoryEmoji;
import ru.orders.exchange.buttons.GenderEmoji;
import ru.orders.exchange.keyboard.ItemUpdateKeyboard;
import ru.orders.exchange.model.Gender;
import ru.orders.exchange.model.Image;
import ru.orders.exchange.model.Item;
import ru.orders.exchange.storage.cache.ItemStorage;
import ru.orders.exchange.transactional.ImageTransactionalService;
import ru.orders.exchange.transactional.ItemTransactionalService;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ItemSender {
    private final ItemTransactionalService itemTransactionalService;
    private final ImageTransactionalService imageTransactionalService;
    private final TelegramClient telegramClient;
    private final MessageSender messageUtils;
    private final ItemStorage itemStorage;

    public void sendItem(Message message, Integer count) {
        Item repoItem = new Item();
        if (itemStorage.contains(message.getChatId())) {
            repoItem = itemStorage.getItemByCount(message.getChatId(), count);
        } else {
            repoItem = itemTransactionalService.findByChatIdAndCountWithImages(message.getChatId(), count);
        }
        if (repoItem.getImages().size() == 1) {
            sendPhoto(repoItem);
        } else {
            sendMediaGroup(repoItem);
        }
        messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Подсказка по редактированию вещи /edit", ItemUpdateKeyboard.getReplyKeyBoard());
    }

    public void sendItemWithKeyboard(Message message, Integer count) {
        sendItem(message, count);
        messageUtils.sendMessageWithKeyboardDown(message.getChatId(), " ", ItemUpdateKeyboard.getReplyKeyBoard());
    }

    public String getCategoryEmoji(Item item) {
        switch (item.getCategory().getName()) {
            case "Футболка" -> {
                return CategoryEmoji.shirt; // Футболка
            }
            case "Штаны" -> {
                return CategoryEmoji.pants; // Брюки
            }
            case "Обувь" -> {
                return CategoryEmoji.shoes; // Обувь
            }
            case "Куртка" -> {
                return CategoryEmoji.jacket; // Верхняя одежда
            }
            case "Шорты" -> {
                return CategoryEmoji.shorts; // Шорты
            }
            case "Толстовка" -> {
                return CategoryEmoji.sweater; // Шорты
            }
            case "Аксессуары" -> {
                return CategoryEmoji.accessories; // Аксессуары
            }
            default -> {
                return "ZZZ"; // Неизвестная категория
            }
        }
    }

    public SendPhoto getPhoto(Item item) {
        Image image = imageTransactionalService.findByItemChatIdAndItemCount(item.getChatId(), item.getCount());
        if (image.getImageData() == null) {
            return null;
        }

        return SendPhoto.builder().photo(new InputFile(image.getFileId())).chatId(item.getChatId()).build();
    }

    public String getWardrobe(Message message) {
        List<Item> items = itemTransactionalService.findAllByChatIdOrderByCountAsc(message.getChatId());
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("Небольшой обзор твоего гардероба:\n\n");
        for (Item i : items) {
            stringBuilder.append(String.format("%s. %s %s\n", i.getCount(), getCategoryEmoji(i), i.getName()));
        }
        return stringBuilder.toString();
    }

    public String getItemGenderEmoji(Gender gender) {
        if (gender.equals(Gender.MALE)) {
            return GenderEmoji.man;
        }
        if (gender.equals(Gender.FEMALE)) {
            return GenderEmoji.girl;
        }
        if (gender.equals(Gender.UNISEX)) {
            return GenderEmoji.unknown;
        }
        return "Кто ты и как так получилось?";
    }

    private void sendPhoto(Item item) {
        SendPhoto sendPhoto = getPhoto(item);
        sendPhoto.setCaption(String.format(
                "<b>Вещь #%s</b>\n<b>Название:</b> %s\n<b>Описание:</b> %s\n<b>Пол:</b> %s\n<b>Категория:</b> %s\n<b>Цена:</b> %d₽",
                item.getCount(),
                item.getName(),
                item.getDescription(),
                getItemGenderEmoji(item.getGender()),
                item.getCategory().getName(),
                item.getPrice()));
        sendPhoto.setParseMode("HTML");
        try {
            telegramClient.execute(sendPhoto);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

    private SendMediaGroup getSendMediaGroup(List<String> fileIds, Item item) {
        List<InputMedia> media = new ArrayList<>();
        for (int i = 0; i < fileIds.size(); i++) {
            InputMediaPhoto mediaPhoto = new InputMediaPhoto(fileIds.get(i));
            if (i == 0) {
                mediaPhoto.setCaption(String.format(
                        "<b>Вещь #%s</b>\n<b>Название:</b> %s\n<b>Описание:</b> %s\n<b>Пол:</b> %s\n<b>Категория:</b> %s\n<b>Цена:</b> %d₽",
                        item.getCount(),
                        item.getName(),
                        item.getDescription(),
                        getItemGenderEmoji(item.getGender()),
                        item.getCategory().getName(),
                        item.getPrice()
                ));
                mediaPhoto.setParseMode("HTML");
            }
            media.add(mediaPhoto);
        }

        return new SendMediaGroup(item.getChatId().toString(), media);
    }

    private void sendMediaGroup(Item item) {
        List<String> fileIds = new ArrayList<>();

        for (int i = 0; i < item.getImages().size(); i++) {
            fileIds.add(item.getImages().get(i).getFileId());
        }
        SendMediaGroup mediaGroup = getSendMediaGroup(fileIds, item);
//        mediaGroup.setReplyMarkup(UpdateItemKeyboard.getReplyKeyBoard());
        try {
            telegramClient.execute(mediaGroup);
        } catch (
                TelegramApiException e) {
            e.printStackTrace();
        }
    }

}
