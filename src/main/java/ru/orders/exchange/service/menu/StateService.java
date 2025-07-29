package ru.orders.exchange.service.menu;

import org.telegram.telegrambots.meta.api.objects.message.Message;

public interface StateService {
    public void doWork(Message message);

    String MAIN_MENU = "MENU";
    String REGISTER = "REGISTER";
    String PROFILE = "PROFILE";
    String WARDROBE = "WARDROBE";
    String REVIEW = "REVIEW";
}
