package ru.orders.exchange.exchange.keyboard;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import ru.orders.exchange.exchange.buttons.Button;

import java.util.List;

public class CategoryKeyboard {
    private static final KeyboardButton shorts = KeyboardButton.builder()
            .text("Шорты")
            .build();
    private static final KeyboardButton shoes = KeyboardButton.builder()
            .text("Обувь")
            .build();
    private static final KeyboardButton jackets = KeyboardButton.builder()
            .text("Куртка")
            .build();
    public static final KeyboardButton shirts = KeyboardButton.builder()
            .text("Футболка")
            .build();
    public static final KeyboardButton sweater = KeyboardButton.builder()
            .text("Толстовка")
            .build();
    public static final KeyboardButton pants = KeyboardButton.builder()
            .text("Штаны")
            .build();
    public static final KeyboardButton
            accessories = KeyboardButton.builder()
            .text("Аксессуары")
            .build();
    public static final KeyboardButton back = KeyboardButton.builder()
            .text(Button.backToMenu)
            .build();
    private static final List<KeyboardRow> keyboardRows = List.of(
            new KeyboardRow(sweater, shorts),
            new KeyboardRow(shoes, pants),
            new KeyboardRow(shirts, jackets),
            new KeyboardRow(accessories),
            new KeyboardRow(back)
    );

    public static ReplyKeyboardMarkup getReplyKeyBoard() {
        ReplyKeyboardMarkup replyKeyboardMarkup = new ReplyKeyboardMarkup(keyboardRows);
        replyKeyboardMarkup.setResizeKeyboard(true);
        replyKeyboardMarkup.setOneTimeKeyboard(false);
        replyKeyboardMarkup.setSelective(false);
        return replyKeyboardMarkup;
    }
}
