package ru.orders.exchange.exchange.keyboard;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import ru.orders.exchange.exchange.buttons.Button;
import ru.orders.exchange.exchange.model.Item;

import java.util.ArrayList;
import java.util.List;

public class ClothesKeyboard {

    public final List<KeyboardButton> buttons = new ArrayList<>();

    public ClothesKeyboard(List<Item> items) {
        if (!items.isEmpty()) {
            List<Integer> itemCounts = items.stream()
                    .map(Item::getCount)
                    .toList();

            for (Integer item : itemCounts) {
                buttons.add(KeyboardButton.builder()
                        .text(item.toString())
                        .build());
            }
        }
    }

    public ReplyKeyboardMarkup getReplyKeyBoard() {
        List<KeyboardRow> keyboardRows = new ArrayList<>();

        KeyboardRow itemsButtons = new KeyboardRow();
        KeyboardRow funcButtons = new KeyboardRow(new KeyboardButton(Button.backToMenu));
        if (buttons.size() != 5) {
            itemsButtons.add(Button.addClothes);
        }
        itemsButtons.addAll(buttons);
        keyboardRows.add(itemsButtons);
        keyboardRows.add(funcButtons);
        ReplyKeyboardMarkup replyKeyboardMarkup = new ReplyKeyboardMarkup(keyboardRows);
        replyKeyboardMarkup.setResizeKeyboard(true);
        replyKeyboardMarkup.setOneTimeKeyboard(false);
        replyKeyboardMarkup.setSelective(false);
        return replyKeyboardMarkup;
    }
}
