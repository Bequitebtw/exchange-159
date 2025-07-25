package ru.orders.exchange.exchange.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.telegram.telegrambots.meta.api.methods.GetFile;
import org.telegram.telegrambots.meta.api.objects.File;
import org.telegram.telegrambots.meta.api.objects.PhotoSize;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import ru.orders.exchange.exchange.buttons.GenderEmoji;
import ru.orders.exchange.exchange.keyboard.*;
import ru.orders.exchange.exchange.model.*;
import ru.orders.exchange.exchange.repository.CategoryRepository;
import ru.orders.exchange.exchange.repository.ItemRepository;
import ru.orders.exchange.exchange.repository.UserRepository;
import ru.orders.exchange.exchange.sender.ItemSender;
import ru.orders.exchange.exchange.states.ClotheState;
import ru.orders.exchange.exchange.states.ItemState;
import ru.orders.exchange.exchange.storage.ClothesStorage;
import ru.orders.exchange.exchange.storage.ItemStorage;
import ru.orders.exchange.exchange.storage.RefillItemUserStorage;
import ru.orders.exchange.exchange.storage.StatesStorage;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class ItemService {

    private final ItemRepository itemRepository;
    private final MessageUtils messageUtils;
    private final StatesStorage statesStorage;
    private final ItemStorage itemStorage;
    private final ClothesStorage clothesStorage;
    private final RefillItemUserStorage refillItemUserStorage;
    private final TelegramClient telegramClient;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ItemSender itemSender;
    private final String token;

    private final ReFillItemService reFillItemService;

    @Autowired
    public ItemService(StatesStorage statesStorage, ReFillItemService reFillItemService, RefillItemUserStorage refillItemUserStorage, ItemSender itemSender, CategoryRepository categoryRepository, UserRepository userRepository, ItemRepository itemRepository, MessageUtils messageUtils, ItemStorage itemStorage, ClothesStorage clothesStorage, TelegramClient telegramClient, @Value("${telegram.bot.token}") String token) {
        this.reFillItemService = reFillItemService;
        this.statesStorage = statesStorage;
        this.itemSender = itemSender;
        this.refillItemUserStorage = refillItemUserStorage;
        this.itemRepository = itemRepository;
        this.categoryRepository = categoryRepository;
        this.messageUtils = messageUtils;
        this.itemStorage = itemStorage;
        this.userRepository = userRepository;
        this.clothesStorage = clothesStorage;
        this.telegramClient = telegramClient;
        this.token = token;
    }

    public void addItem(Message message) {
        List<Item> items = itemRepository.findAllByChatIdOrderByCountAsc(message.getChatId());
        if (items.size() == 5) {
            messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Вы добавили максимальное количество вещей", new ClothesKeyboard(items).getReplyKeyBoard());
            return;
        }
        if (items.isEmpty()) {
            Item item = new Item();
            item.setCount(1);
            clothesStorage.setState(message.getChatId(), ClotheState.FIRST);
            itemStorage.setState(message.getChatId(), item, ItemState.NAME);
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
            clothesStorage.setState(message.getChatId(), ClotheState.FIRST);
        } else if (count == 2) {
            clothesStorage.setState(message.getChatId(), ClotheState.SECOND);
        } else if (count == 3) {
            clothesStorage.setState(message.getChatId(), ClotheState.THIRD);
        } else if (count == 4) {
            clothesStorage.setState(message.getChatId(), ClotheState.FOURTH);
        } else if (count == 5) {
            clothesStorage.setState(message.getChatId(), ClotheState.FIFTH);
        }
        itemStorage.setState(message.getChatId(), item, ItemState.NAME);
        messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Название вашей вещи", BackSingleKeyBoard.getReplyKeyBoard());

    }


    @Transactional
    public void doWork(Message message, Integer count) {
        if (refillItemUserStorage.contains(message.getChatId())) {
            reFillItemService.doWork(message, count);
            return;
        }
        if (itemRepository.existsByChatIdAndCount(message.getChatId(), count)) {
            itemSender.sendItem(message, count);
            refillItemUserStorage.setState(message.getChatId());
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
                itemStorage.setState(message.getChatId(), item, ItemState.CATEGORY);
                messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Выберите категорию", CategoryKeyboard.getReplyKeyBoard());
            }
            case CATEGORY -> {
                if (message.hasText()) {
                    String categoryName = message.getText();
                    Category category = categoryRepository.findByName(categoryName);
                    if (category != null) {
                        item.setCategory(category);
                        itemStorage.setState(message.getChatId(), item, ItemState.DESCRIPTION);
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
                itemStorage.setState(message.getChatId(), item, ItemState.GENDER);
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
                    itemStorage.setState(message.getChatId(), item, ItemState.PRICE);
                    messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Какая цена у этой вещи?", BackSingleKeyBoard.getReplyKeyBoard());
                } else {
                    messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Недопустимый пол)", GenderKeyBoard.getReplyKeyBoard());
                }
            }
            case PRICE -> {
                try {
                    Integer price = Integer.parseInt(message.getText());
                    item.setPrice(price);
                    itemStorage.setState(message.getChatId(), item, ItemState.PHOTO);
                    messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Отправьте фото вашей вещи(максимум 3)", BackSingleKeyBoard.getReplyKeyBoard());
                } catch (NumberFormatException e) {
                    messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Неправильный формат сообщения", BackSingleKeyBoard.getReplyKeyBoard());
                }
            }
            case PHOTO -> {
                if (message.hasText()) {
                    if (message.getText().equals("Оставить текущие")) {
                        saveItemToDataBase(message, item);
                        setClotheState(count, message);
                        itemSender.sendItem(message, count);
                        return;
                    }
                }
                if (message.hasPhoto() && !message.hasText()) {
                    List<PhotoSize> photos = message.getPhoto();
                    Map<String, PhotoSize> bestPhotos = new HashMap<>();

                    for (PhotoSize photo : photos) {
                        String fileUniqueId = photo.getFileUniqueId();
                        bestPhotos.merge(fileUniqueId, photo, (p1, p2) ->
                                p1.getFileSize() > p2.getFileSize() ? p1 : p2);
                    }


                    for (PhotoSize photo : bestPhotos.values()) {
                        GetFile getFile = GetFile.builder()
                                .fileId(photo.getFileId())
                                .build();

                        try {
                            File file = telegramClient.execute(getFile);
                            if (file == null) {
                                continue;
                            }

                            String filePath = file.getFilePath();
                            String fileUrl = "https://api.telegram.org/file/bot" + token + "/" + filePath;
                            byte[] imageBytes = downloadFile(fileUrl);

                            if (imageBytes == null) {
                                continue;
                            }

                            Image image = new Image();
                            image.setItem(item);
                            image.setPhotoPath(filePath);
                            image.setImageData(imageBytes);
                            image.setFileId(photo.getFileId());
                            item.getImages().add(image);
                            count = item.getImages().size();
                            messageUtils.sendMessageWithKeyboardDown(message.getChatId(), String.format("Фото %s/3 Добавлено", count), PhotoKeyboard.getReplyKeyBoard());
                            if (item.getImages().size() == 3) {
                                saveItemToDataBase(message, item);
                                itemSender.sendItem(message, item.getCount());
                                setClotheState(count, message);
                                return;
                            }
                            return;
                        } catch (TelegramApiException e) {
                            System.err.println("Ошибка при получении файла от Telegram: " + e.getMessage());
                            e.printStackTrace();
                        }
                        return;
                    }
                }
                messageUtils.sendMessageWithKeyboardDown(message.getChatId(), "Недопустимый формат, отправьте фото!", BackSingleKeyBoard.getReplyKeyBoard());
            }

        }
    }

    public void setClotheState(Integer count, Message message) {
        statesStorage.setState(message.getChatId(), State.CLOTHES);
        refillItemUserStorage.setState(message.getChatId());
        if (count == 1) {
            clothesStorage.setState(message.getChatId(), ClotheState.FIRST);
        } else if (count == 2) {
            clothesStorage.setState(message.getChatId(), ClotheState.SECOND);
        } else if (count == 3) {
            clothesStorage.setState(message.getChatId(), ClotheState.THIRD);
        } else if (count == 4) {
            clothesStorage.setState(message.getChatId(), ClotheState.FOURTH);
        } else if (count == 5) {
            clothesStorage.setState(message.getChatId(), ClotheState.FIFTH);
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


    public byte[] downloadFile(String fileUrl) {
        try {
            URL url = new URL(fileUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.connect();

            int responseCode = connection.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) {
                throw new RuntimeException("Failed to download file: HTTP code " + responseCode);
            }

            try (InputStream inputStream = connection.getInputStream();
                 ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    baos.write(buffer, 0, bytesRead);
                }
                return baos.toByteArray();
            }
        } catch (Exception e) {
            return null;
        }
    }


}



