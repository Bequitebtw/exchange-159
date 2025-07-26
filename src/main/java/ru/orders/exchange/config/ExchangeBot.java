package ru.orders.exchange.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.longpolling.interfaces.LongPollingUpdateConsumer;
import org.telegram.telegrambots.longpolling.starter.SpringLongPollingBot;
import ru.orders.exchange.service.UpdateConsumer;

@Component
public class ExchangeBot implements SpringLongPollingBot {
    private final UpdateConsumer updateConsumer;
    private final String token;

    public ExchangeBot(UpdateConsumer updateConsumer, @Value("${telegram.bot.token}") String token) {
        this.updateConsumer = updateConsumer;
        this.token = token;
    }

    @Override
    public String getBotToken() {
        return token;
    }

    @Override
    public LongPollingUpdateConsumer getUpdatesConsumer() {
        return updateConsumer;
    }

}
