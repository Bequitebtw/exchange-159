package ru.orders.exchange.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.longpolling.interfaces.LongPollingUpdateConsumer;
import org.telegram.telegrambots.longpolling.starter.SpringLongPollingBot;
import ru.orders.exchange.TelegramUpdateConsumer;

@Configuration
public class ExchangeBot implements SpringLongPollingBot {
    private final TelegramUpdateConsumer telegramUpdateConsumer;
    private final String token;


    public ExchangeBot(TelegramUpdateConsumer telegramUpdateConsumer, @Value("${telegram.bot.token}") String token) {
        this.telegramUpdateConsumer = telegramUpdateConsumer;
        this.token = token;
    }

    @Override
    public String getBotToken() {
        return token;
    }

    @Override
    public LongPollingUpdateConsumer getUpdatesConsumer() {
        return telegramUpdateConsumer;
    }

}
