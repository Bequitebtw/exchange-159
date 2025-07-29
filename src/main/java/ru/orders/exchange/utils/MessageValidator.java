package ru.orders.exchange.utils;

import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.orders.exchange.buttons.Button;

@Component
public class MessageValidator {
    public boolean isValidText(Message message) {
        if (message.hasText()) {
            if (message.getText().startsWith("/")) {
                return false;
            }
        } else {
            return false;
        }
        return true;
    }

    public boolean isBackButton(Message message) {
        if (message.hasText()) {
            return message.getText().equals(Button.back);
        }
        return false;
    }

    public boolean hasNoDigits(String str) {
        return !str.matches(".*\\d.*");
    }

}
