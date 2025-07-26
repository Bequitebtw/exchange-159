package ru.orders.exchange.storage;

import org.springframework.stereotype.Component;
import ru.orders.exchange.states.ProfileState;
import ru.orders.exchange.storage.state.StateStorage;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ProfileStateStorage implements StateStorage {
    Map<Long, ProfileState> profileStates = new ConcurrentHashMap<>();

    @Override
    public void clear(Long chatId) {
        profileStates.remove(chatId);
    }

    public ProfileState getState(Long chatId) {
        return profileStates.get(chatId);
    }

    public Boolean contains(Long chatId) {
        return profileStates.containsKey(chatId);
    }

    public void setState(Long chatId, ProfileState profileState) {
        profileStates.put(chatId, profileState);
    }

}
