package ru.orders.exchange.exchange.service;

import org.telegram.telegrambots.meta.api.objects.message.Message;

public interface StatesService {
    public void doWork(Message message);

    String MAIN_MENU = "MAIN_MENU";
    String REGISTER_QUESTIONNAIRE = "REGISTER_QUESTIONNAIRE";
    String PROFILE_QUESTIONNAIRE = "PROFILE_QUESTIONNAIRE";
    String CLOTHES = "CLOTHES";
    String REVIEW = "REVIEW";

}
