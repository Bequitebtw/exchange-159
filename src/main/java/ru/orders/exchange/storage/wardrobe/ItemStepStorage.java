package ru.orders.exchange.storage.wardrobe;

import org.springframework.stereotype.Component;
import ru.orders.exchange.model.Item;
import ru.orders.exchange.steps.ItemStep;
import ru.orders.exchange.storage.AbstractStepStorage;

@Component
public class ItemStepStorage extends AbstractStepStorage<Long, Item, ItemStep> {


}
