package ru.orders.exchange.exchange.keyboard;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import ru.orders.exchange.exchange.buttons.CategoryEmoji;
import ru.orders.exchange.exchange.buttons.GenderEmoji;

import java.util.List;

public class GenderKeyBoard {
    public static final KeyboardButton man = KeyboardButton.builder()
            .text(GenderEmoji.man)
            .build();
    public static final KeyboardButton girl = KeyboardButton.builder()
            .text(GenderEmoji.girl)
            .build();
    public static final KeyboardButton unknown = KeyboardButton.builder()
            .text(GenderEmoji.unknown)
            .build();
    private static final List<KeyboardRow> keyboardRows = List.of(
            new KeyboardRow(List.of(man, girl)),
            new KeyboardRow(List.of(unknown))
    );

    public static ReplyKeyboardMarkup getReplyKeyBoard() {
        ReplyKeyboardMarkup replyKeyboardMarkup = new ReplyKeyboardMarkup(keyboardRows);
        replyKeyboardMarkup.setResizeKeyboard(true);
        replyKeyboardMarkup.setOneTimeKeyboard(false);
        replyKeyboardMarkup.setSelective(false);
        return replyKeyboardMarkup;
    }
}
