package ru.orders.exchange.exchange.keyboard;


import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import java.util.List;

public class SingleKeyboard {

    public final KeyboardButton button;

    public SingleKeyboard(String text) {
        button = KeyboardButton.builder()
                .text(text)
                .build();
    }

    public ReplyKeyboardMarkup getReplyKeyBoard() {
        List<KeyboardRow> keyboardRows = List.of(
                new KeyboardRow(button));

        ReplyKeyboardMarkup replyKeyboardMarkup = new ReplyKeyboardMarkup(keyboardRows);
        replyKeyboardMarkup.setResizeKeyboard(true);
        replyKeyboardMarkup.setOneTimeKeyboard(false);
        replyKeyboardMarkup.setSelective(false);
        return replyKeyboardMarkup;
    }
}
