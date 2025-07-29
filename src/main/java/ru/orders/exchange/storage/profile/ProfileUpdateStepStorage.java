package ru.orders.exchange.storage.profile;

import org.springframework.stereotype.Component;
import ru.orders.exchange.model.User;
import ru.orders.exchange.steps.ProfileUpdateStep;
import ru.orders.exchange.storage.AbstractStepStorage;

@Component
public class ProfileUpdateStepStorage extends AbstractStepStorage<Long,User, ProfileUpdateStep> {

}
