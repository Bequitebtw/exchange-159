package ru.orders.exchange.storage.wardrobe;

import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Component;
import ru.orders.exchange.model.Image;
import ru.orders.exchange.storage.StateStorage;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class PhotoUpdateStorage implements StateStorage {

    private final Map<Long, Pair<List<Image>, List<Image>>> userPhotos = new ConcurrentHashMap<>();

    public void addCurrentPhotos(Long chatId, List<Image> images) {
        userPhotos.put(chatId, Pair.of(new ArrayList<>(), images));
    }

    public boolean contains(Long chatId) {
        return userPhotos.containsKey(chatId);
    }

    public Image getOldImage(Long chatId, Integer index) {
        return userPhotos.get(chatId).getRight().get(index);
    }

    public Integer getCurrentPhotoSize(Long chatId) {
        return userPhotos.get(chatId).getLeft().size();
    }

    public void addNewPhoto(Long chatId, Image image) {
        userPhotos.get(chatId).getLeft().add(image);
    }

    public List<Image> getNewPhotos(Long chatId) {
        return userPhotos.get(chatId).getLeft();
    }

    public Integer getOldPhotoSize(Long chatId) {
        return userPhotos.get(chatId).getRight().size();
    }


    @Override
    public void remove(Long chatId) {
        userPhotos.remove(chatId);
    }

    @Override
    public void save(Long chatId, Object state) {

    }

    @Override
    public Object get(Long chatId) {
        return null;
    }
}
