package ru.orders.exchange.sender;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendAnimation;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

@Component
@RequiredArgsConstructor
public class MessageSender {
    private final TelegramClient telegramClient;

    public void sendMessage(Long chatId, String text) {
        try {
            telegramClient.execute(
                    SendMessage.builder()
                            .chatId(chatId.toString())
                            .text(text)
                            .build()
            );
        } catch (TelegramApiException e) {
            System.out.println(e.getMessage());
        }
    }

    public void sendErrorCommand(Long chatId) {
        try {
            telegramClient.execute(
                    SendMessage.builder()
                            .chatId(chatId.toString())
                            .text("Такой команды нет")
                            .build()
            );
        } catch (TelegramApiException e) {
            System.out.println(e.getMessage());
        }
    }

    public void sendMessageWithKeyboardDown(SendMessage sendMessage, ReplyKeyboardMarkup replyKeyboardMarkup) {
        try {
            sendMessage.setReplyMarkup(replyKeyboardMarkup);
            telegramClient.execute(sendMessage);
        } catch (TelegramApiException e) {
            System.out.println(e.getMessage());
        }
    }

    public void sendMessageWithKeyboardDown(Long chatId, String text, ReplyKeyboardMarkup replyKeyboardMarkup) {
        try {
            telegramClient.execute(
                    SendMessage.builder()
                            .chatId(chatId.toString())
                            .text(text)
                            .replyMarkup(replyKeyboardMarkup)
                            .build()
            );
        } catch (TelegramApiException e) {
            System.out.println(e.getMessage());
        }
    }

    public void sendGif(SendAnimation sendAnimation) {
        try {
            telegramClient.execute(sendAnimation);
        } catch (TelegramApiException e) {
            System.out.println(e.getMessage());
        }
    }

}