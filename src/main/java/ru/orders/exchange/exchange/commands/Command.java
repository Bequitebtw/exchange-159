package ru.orders.exchange.exchange.commands;

import org.telegram.telegrambots.meta.api.objects.message.Message;

public interface Command {
    String REFILL = "/refill";
    String START = "/start";
    String PROFILE = "/profile";
    String CANCEL = "/cancel";
    String DELETE = "/delete";
    String STOP = "/stop";
    String MENU = "/menu";
    String CLOTHES = "/clothes";
    String INFO = "/info";
    String REVIEW = "/review";

    public void execute(Message message);

}
