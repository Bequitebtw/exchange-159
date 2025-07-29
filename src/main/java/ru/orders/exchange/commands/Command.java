package ru.orders.exchange.commands;

import org.telegram.telegrambots.meta.api.objects.message.Message;

public interface Command {
    String POIZON = "/159";
    String PROFILE = "/profile";
    String MENU = "/menu";
    String CLOTHES = "/clothes";
    String REVIEW = "/review";
    String SEARCH = "/search";
    String START = "/start";
    String HELP = "/help";
    String ABOUT = "/about";
    public void execute(Message message);

}
