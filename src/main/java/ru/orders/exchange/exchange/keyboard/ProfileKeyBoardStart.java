package ru.orders.exchange.exchange.keyboard;

import lombok.Getter;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import ru.orders.exchange.exchange.buttons.Button;

import java.util.List;

@Getter
public class ProfileKeyBoardStart {
    public static final KeyboardButton profileButton = KeyboardButton.builder()
            .text("\uD83D\uDD04 Заполнить заново")
            .build();
    public static final KeyboardButton addClothes = KeyboardButton.builder()
            .text("\uD83D\uDFE2 Возобновить профиль")
            .build();
    public static final KeyboardButton back = KeyboardButton.builder()
            .text(Button.backToMenu)
            .build();
    private static final List<KeyboardRow> keyboardRows = List.of(
            new KeyboardRow(List.of(profileButton, addClothes)),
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
