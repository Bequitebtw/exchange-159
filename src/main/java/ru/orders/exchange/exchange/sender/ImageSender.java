package ru.orders.exchange.exchange.sender;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import ru.orders.exchange.exchange.keyboard.SingleKeyboard;
import ru.orders.exchange.exchange.model.Image;
import ru.orders.exchange.exchange.model.Item;
import ru.orders.exchange.exchange.repository.ItemRepository;

@Component
@RequiredArgsConstructor
public class ImageSender {
    private final ItemRepository itemRepository;
    private final TelegramClient telegramClient;

    public void sendImage(Message message, Integer count) {
        Item repoItem = itemRepository.findByChatIdAndCount(message.getChatId(), count);
        sendImage(repoItem);
    }

    private void sendImage(Item item) {
        SendPhoto sendPhoto = getPhoto(item);
        sendPhoto.setReplyMarkup(new SingleKeyboard("Ну и хуйня брат)").getReplyKeyBoard());
        try {
            telegramClient.execute(sendPhoto);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

    public SendPhoto getPhoto(Item item) {
        Image image = item.getImages().getFirst();
        if (image.getImageData() == null) {
            return null;
        }

        return SendPhoto.builder().photo(new InputFile(image.getFileId())).chatId(item.getChatId()).build();
    }
}