package ru.orders.exchange.storage.menu;

import org.springframework.stereotype.Component;
import ru.orders.exchange.model.User;
import ru.orders.exchange.steps.RegisterStep;
import ru.orders.exchange.storage.AbstractStepStorage;

@Component
public class RegisterStepStorage extends AbstractStepStorage<Long, User, RegisterStep> {

}
