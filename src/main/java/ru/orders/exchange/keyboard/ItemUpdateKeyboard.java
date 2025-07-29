package ru.orders.exchange.keyboard;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import ru.orders.exchange.buttons.Button;

import java.util.List;

public class ItemUpdateKeyboard {
    private static final KeyboardButton changePhoto = KeyboardButton.builder()
            .text(Button.changePhoto)
            .build();
    private static final KeyboardButton changeDescription = KeyboardButton.builder()
            .text(Button.changeDescription)
            .build();
    private static final KeyboardButton changeName = KeyboardButton.builder()
            .text(Button.changeName)
            .build();
    public static final KeyboardButton changeGender = KeyboardButton.builder()
            .text(Button.changeGender)
            .build();
    public static final KeyboardButton changePrice = KeyboardButton.builder()
            .text(Button.changePrice)
            .build();
    public static final KeyboardButton backToMenu = KeyboardButton.builder()
            .text(Button.home)
            .build();
    public static final KeyboardButton back = KeyboardButton.builder()
            .text(Button.back)
            .build();
    public static final KeyboardButton delete = KeyboardButton.builder()
            .text(Button.delete)
            .build();
    public static final KeyboardButton changeCategory = KeyboardButton.builder()
            .text(Button.changeCategory)
            .build();
    private static final List<KeyboardRow> keyboardRows = List.of(
            new KeyboardRow(List.of(changeName, changePhoto, changeDescription)),
            new KeyboardRow(List.of(changeGender, changePrice, changeCategory)),
            new KeyboardRow(List.of(back, backToMenu)),
            new KeyboardRow(delete)
    );

    public static ReplyKeyboardMarkup getReplyKeyBoard() {
        ReplyKeyboardMarkup replyKeyboardMarkup = new ReplyKeyboardMarkup(keyboardRows);
        replyKeyboardMarkup.setResizeKeyboard(true);
        replyKeyboardMarkup.setOneTimeKeyboard(false);
        replyKeyboardMarkup.setSelective(false);
        return replyKeyboardMarkup;
    }
}
