package ru.orders.exchange.keyboard;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import java.util.List;

public class LocationUpdateKeyboard {
    private final KeyboardButton button;
    public final KeyboardButton location = KeyboardButton.builder()
            .text("Отправить местоположение 📍")
            .requestLocation(true)
            .build();

    public LocationUpdateKeyboard(String text) {
        button = KeyboardButton.builder()
                .text(text)
                .build();
    }

    public ReplyKeyboardMarkup getReplyKeyBoard() {
        List<KeyboardRow> keyboardRows = List.of(
                new KeyboardRow(List.of(location)),
                new KeyboardRow(List.of(button))
        );
        ReplyKeyboardMarkup replyKeyboardMarkup = new ReplyKeyboardMarkup(keyboardRows);
        replyKeyboardMarkup.setResizeKeyboard(true);
        replyKeyboardMarkup.setOneTimeKeyboard(false);
        replyKeyboardMarkup.setSelective(false);
        return replyKeyboardMarkup;
    }
}
