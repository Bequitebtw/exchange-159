package ru.orders.exchange.keyboard;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import ru.orders.exchange.buttons.Button;

import java.util.ArrayList;
import java.util.List;

public class UpdatePhotoKeyboard {

    private final static KeyboardButton over = KeyboardButton.builder()
            .text(Button.over)
            .build();
    private final static KeyboardButton stay = KeyboardButton.builder()
            .text("Оставить текущие")
            .build();

    public static ReplyKeyboardMarkup getReplyKeyBoard() {
        List<KeyboardRow> keyboardRows = new ArrayList<>();
        keyboardRows.add(new KeyboardRow(stay));
        keyboardRows.add(new KeyboardRow(over));
        ReplyKeyboardMarkup replyKeyboardMarkup = new ReplyKeyboardMarkup(keyboardRows);
        replyKeyboardMarkup.setResizeKeyboard(true);
        replyKeyboardMarkup.setOneTimeKeyboard(false);
        replyKeyboardMarkup.setSelective(false);
        return replyKeyboardMarkup;
    }
}
