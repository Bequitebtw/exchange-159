package ru.orders.exchange.storage.wardrobe;

import org.springframework.stereotype.Component;
import ru.orders.exchange.steps.ItemCreationStep;
import ru.orders.exchange.storage.AbstractStepStorage;

@Component
public class ItemCreateStepStorage extends AbstractStepStorage<Long, Integer, ItemCreationStep> {

}