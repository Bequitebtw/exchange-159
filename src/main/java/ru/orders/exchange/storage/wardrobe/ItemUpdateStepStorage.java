package ru.orders.exchange.storage.wardrobe;

import org.springframework.stereotype.Component;
import ru.orders.exchange.steps.ItemUpdateStep;
import ru.orders.exchange.storage.AbstractStepStorage;


//Хуй знает как назвать класс короче он хранит что пользователь открыл вещь щас
@Component
public class ItemUpdateStepStorage extends AbstractStepStorage<Long, Integer, ItemUpdateStep> {

}
