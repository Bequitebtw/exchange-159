package ru.orders.exchange.keyboard;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import ru.orders.exchange.buttons.Button;

import java.util.List;

public class BackDoubleKeyboard {
    public static final KeyboardButton backToMenu = KeyboardButton.builder()
            .text(Button.backToMenu)
            .build();
    public static final KeyboardButton back = KeyboardButton.builder()
            .text(Button.back)
            .build();

    private static final List<KeyboardRow> keyboardRows = List.of(
            new KeyboardRow(List.of(back, backToMenu))
    );

    public static ReplyKeyboardMarkup getReplyKeyBoard() {
        ReplyKeyboardMarkup replyKeyboardMarkup = new ReplyKeyboardMarkup(keyboardRows);
        replyKeyboardMarkup.setResizeKeyboard(true);
        replyKeyboardMarkup.setOneTimeKeyboard(false);
        replyKeyboardMarkup.setSelective(false);
        return replyKeyboardMarkup;
    }
}
