package ru.orders.exchange.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.orders.exchange.buttons.Button;
import ru.orders.exchange.exception.UserNotFoundException;
import ru.orders.exchange.model.User;
import ru.orders.exchange.repository.UserRepository;
import ru.orders.exchange.sender.ProfileSender;
import ru.orders.exchange.service.profile.ChangeAccountActivityService;
import ru.orders.exchange.service.profile.ReFillProfileService;
import ru.orders.exchange.states.ProfileState;
import ru.orders.exchange.storage.ProfileStateStorage;

@Service(StateService.PROFILE)
@RequiredArgsConstructor
public class ProfileService implements StateService {
    private final UserRepository userRepository;
    private final ProfileSender profileSender;
    private final ProfileStateStorage profileStateStorage;
    private final ReFillProfileService reFillProfileService;
    private final ChangeAccountActivityService changeAccountActivityService;

    @Override
    public void doWork(Message message) {
        if (!profileStateStorage.contains(message.getChatId())) {
            profileStateStorage.setState(message.getChatId(), ProfileState.PROFILE);
            profileSender.sendProfile(message);
            return;
        }

        if (message.getText().equals(Button.refillProfile) || profileStateStorage.getState(message.getChatId()).equals(ProfileState.REFILL)) {
            profileStateStorage.setState(message.getChatId(), ProfileState.REFILL);
            reFillProfileService.updateProfile(message);
            return;
        }
        if (message.getText().equals(Button.startProfile) || message.getText().equals(Button.stopProfile)) {
            User user = userRepository.findById(message.getChatId()).orElseThrow(() -> new UserNotFoundException(message.getChatId()));
            profileStateStorage.setState(message.getChatId(), ProfileState.VISABILITY);
            changeAccountActivityService.changeActivity(message);
        }
    }

}