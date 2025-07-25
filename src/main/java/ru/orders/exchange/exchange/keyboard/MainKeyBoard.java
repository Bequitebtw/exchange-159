package ru.orders.exchange.exchange.keyboard;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import ru.orders.exchange.exchange.buttons.Button;

import java.util.List;

public class MainKeyBoard {
    private static final KeyboardButton profileButton = KeyboardButton.builder()
            .text(Button.myProfile)
            .build();
    private static final KeyboardButton addClothes = KeyboardButton.builder()
            .text(Button.myClothes)
            .build();
    private static final KeyboardButton updateClothes = KeyboardButton.builder()
            .text(Button.startSearch)
            .build();
    private static final KeyboardButton watchClothes = KeyboardButton.builder()
            .text(Button.review)
            .build();

    private static final List<KeyboardRow> keyboardRows = List.of(
            new KeyboardRow(List.of(profileButton, addClothes, updateClothes, watchClothes))
    );

    public static ReplyKeyboardMarkup getReplyKeyBoard() {
        ReplyKeyboardMarkup replyKeyboardMarkup = new ReplyKeyboardMarkup(keyboardRows);
        replyKeyboardMarkup.setResizeKeyboard(true);
        replyKeyboardMarkup.setOneTimeKeyboard(false);
        replyKeyboardMarkup.setSelective(false);
        return replyKeyboardMarkup;
    }
}
