package ru.orders.exchange.exchange.sender;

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
import ru.orders.exchange.exchange.buttons.Button;
import ru.orders.exchange.exchange.buttons.CategoryEmoji;
import ru.orders.exchange.exchange.keyboard.ItemKeyBoard;
import ru.orders.exchange.exchange.model.Image;
import ru.orders.exchange.exchange.model.Item;
import ru.orders.exchange.exchange.repository.ItemRepository;
import ru.orders.exchange.exchange.service.MessageUtils;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ItemSender {
    private final ItemRepository itemRepository;
    private final TelegramClient telegramClient;
    private final MessageUtils messageUtils;

    public void sendItem(Message message, Integer count) {
        Item repoItem = itemRepository.findByChatIdAndCount(message.getChatId(), count);
        if (repoItem.getImages().size() == 1) {
            sendPhoto(repoItem);
        } else {
            sendMediaGroup(repoItem);
        }
        messageUtils.sendMessageWithKeyboardDown(message.getChatId(), String.format("%s - Переименовать вещь\n" +
                        "%s - Изменить фото\n" +
                        "%s - Редактировать описание\n" +
                        "%s - Пол\n" +
                        "%s - Обновить цену\n" +
                        "%s - Изменить категорию", Button.changeName, Button.changePhoto, Button.changeDescription, Button.changeGender, Button.changePrice, Button.changeCategory),
                ItemKeyBoard.getReplyKeyBoard());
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
        Image image = item.getImages().getFirst();
        if (image.getImageData() == null) {
            return null;
        }

        return SendPhoto.builder().photo(new InputFile(image.getFileId())).chatId(item.getChatId()).build();
    }

    public String getWardrobe(Message message) {
        List<Item> items = itemRepository.findAllByChatIdOrderByCountAsc(message.getChatId());
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("Небольшой обзор твоего гардероба:\n\n");
        for (Item i : items) {
            stringBuilder.append(String.format("%s. %s %s\n", i.getCount(), getCategoryEmoji(i), i.getName()));
        }
        return stringBuilder.toString();
    }

    private void sendPhoto(Item item) {
        SendPhoto sendPhoto = getPhoto(item);

        sendPhoto.setCaption(String.format(
                "<b>Вещь #%s</b>\n<b>Название:</b> %s\n<b>Описание:</b> %s\n<b>Пол:</b> %s\n<b>Категория:</b> %s\n<b>Цена:</b> %d₽",
                item.getCount(),
                item.getName(),
                item.getDescription(),
                item.getGender(),
                item.getCategory().getName(),
                item.getPrice()));
        sendPhoto.setParseMode("HTML");
        sendPhoto.setReplyMarkup(ItemKeyBoard.getReplyKeyBoard());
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
                        item.getGender(),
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
        mediaGroup.setReplyMarkup(ItemKeyBoard.getReplyKeyBoard());
        try {
            telegramClient.execute(mediaGroup);
            messageUtils.sendMessageWithKeyboardDown(item.getChatId(), "Ну и хуйня брат)", ItemKeyBoard.getReplyKeyBoard());
        } catch (
                TelegramApiException e) {
            e.printStackTrace();
        }
    }

}
