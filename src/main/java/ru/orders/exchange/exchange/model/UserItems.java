package ru.orders.exchange.exchange.model;

import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
public class UserItems {
    private Map<Long, Map<Integer, Item>> items = new HashMap<>();


    private Item getItemByUserIdAndItemId(Long id, Integer itemId) {
        return items.get(id).get(itemId);
    }

}
