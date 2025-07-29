package ru.orders.exchange.keyboard;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import ru.orders.exchange.buttons.Button;
import ru.orders.exchange.buttons.GenderEmoji;

import java.util.List;

public class GenderKeyboard {
    public static final KeyboardButton man = KeyboardButton.builder()
            .text(GenderEmoji.man)
            .build();
    public static final KeyboardButton girl = KeyboardButton.builder()
            .text(GenderEmoji.girl)
            .build();
    public static final KeyboardButton unknown = KeyboardButton.builder()
            .text(GenderEmoji.unknown)
            .build();
    public static final KeyboardButton over = KeyboardButton.builder()
            .text(Button.over)
            .build();
    private static final List<KeyboardRow> keyboardRows = List.of(
            new KeyboardRow(List.of(girl, man)),
            new KeyboardRow(List.of(unknown)),
            new KeyboardRow(List.of(over))
    );

    public static ReplyKeyboardMarkup getReplyKeyBoard() {
        ReplyKeyboardMarkup replyKeyboardMarkup = new ReplyKeyboardMarkup(keyboardRows);
        replyKeyboardMarkup.setResizeKeyboard(true);
        replyKeyboardMarkup.setOneTimeKeyboard(false);
        replyKeyboardMarkup.setSelective(false);
        return replyKeyboardMarkup;
    }
}
