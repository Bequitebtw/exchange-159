package ru.orders.exchange.keyboard;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import ru.orders.exchange.buttons.Button;

import java.util.List;

public class DeleteKeyboard {
    public static final KeyboardButton yes = KeyboardButton.builder()
            .text(Button.yes)
            .build();
    public static final KeyboardButton no = KeyboardButton.builder()
            .text(Button.no)
            .build();
    private static final List<KeyboardRow> keyboardRows = List.of(
            new KeyboardRow(List.of(yes, no))
    );

    public static ReplyKeyboardMarkup getReplyKeyBoard() {
        ReplyKeyboardMarkup replyKeyboardMarkup = new ReplyKeyboardMarkup(keyboardRows);
        replyKeyboardMarkup.setResizeKeyboard(true);
        replyKeyboardMarkup.setOneTimeKeyboard(false);
        replyKeyboardMarkup.setSelective(false);
        return replyKeyboardMarkup;
    }
}
