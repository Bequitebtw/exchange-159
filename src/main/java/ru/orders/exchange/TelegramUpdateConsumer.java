package ru.orders.exchange;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.objects.Update;
import ru.orders.exchange.utils.UpdateHandlerService;


@Service
@RequiredArgsConstructor
public class TelegramUpdateConsumer implements LongPollingSingleThreadUpdateConsumer {

    private final UpdateHandlerService updateHandlerService;

    @Override
    public void consume(Update update) {
        updateHandlerService.processUpdate(update);
    }
}
