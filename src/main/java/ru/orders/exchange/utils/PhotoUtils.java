package ru.orders.exchange.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.telegram.telegrambots.meta.api.methods.GetFile;
import org.telegram.telegrambots.meta.api.objects.File;
import org.telegram.telegrambots.meta.api.objects.PhotoSize;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import ru.orders.exchange.model.Image;
import ru.orders.exchange.model.Item;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class PhotoUtils {
    private final TelegramClient telegramClient;
    private final String token;

    @Autowired
    public PhotoUtils(TelegramClient telegramClient, @Value("${telegram.bot.token}") String token) {
        this.token = token;
        this.telegramClient = telegramClient;
    }

    public Image getImageFromMessage(Message message){
        List<PhotoSize> photos = message.getPhoto();
        Map<String, PhotoSize> bestPhotos = new HashMap<>();

        for (PhotoSize photo : photos) {
            String fileUniqueId = photo.getFileUniqueId();
            bestPhotos.merge(fileUniqueId, photo, (p1, p2) ->
                    p1.getFileSize() > p2.getFileSize() ? p1 : p2);
        }

        Image image = new Image();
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
                image.setPhotoPath(filePath);
                image.setImageData(imageBytes);
                image.setFileId(photo.getFileId());
                return image;
            } catch (TelegramApiException e) {
                System.err.println("Ошибка при получении файла от Telegram: " + e.getMessage());
                e.printStackTrace();
            }
        }
        return image;
    }

    @Transactional
    public Image saveImageToItem(Item item, Message message) {
        List<PhotoSize> photos = message.getPhoto();
        Map<String, PhotoSize> bestPhotos = new HashMap<>();

        for (PhotoSize photo : photos) {
            String fileUniqueId = photo.getFileUniqueId();
            bestPhotos.merge(fileUniqueId, photo, (p1, p2) ->
                    p1.getFileSize() > p2.getFileSize() ? p1 : p2);
        }

        Image image = new Image();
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
                image.setItem(item);
                image.setPhotoPath(filePath);
                image.setImageData(imageBytes);
                image.setFileId(photo.getFileId());
                item.getImages().add(image);
                return image;
            } catch (TelegramApiException e) {
                System.err.println("Ошибка при получении файла от Telegram: " + e.getMessage());
                e.printStackTrace();
            }
        }
        return image;
    }

    private byte[] downloadFile(String fileUrl) {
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
