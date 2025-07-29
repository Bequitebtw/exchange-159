package ru.orders.exchange.utils;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.orders.exchange.storage.StateStorage;
import ru.orders.exchange.storage.StepStorage;
import ru.orders.exchange.storage.Storage;

import java.util.List;

@Component
@RequiredArgsConstructor
public class CacheCleaner {
    private final List<StateStorage> stateStorage;
    private final List<StepStorage> stepStorage;
    private final List<Storage> storage;

    public void resetCache(Long chatId) {
        stateStorage.forEach(storage -> storage.remove(chatId));
        stepStorage.forEach(storage -> storage.remove(chatId));
        storage.forEach(storage -> storage.remove(chatId));
    }
}
