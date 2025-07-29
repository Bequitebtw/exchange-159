package ru.orders.exchange.service.menu;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.orders.exchange.buttons.Button;
import ru.orders.exchange.sender.ProfileSender;
import ru.orders.exchange.service.profile.ChangeAccountActivityService;
import ru.orders.exchange.service.profile.ProfileUpdateService;
import ru.orders.exchange.states.ProfileState;
import ru.orders.exchange.storage.menu.ProfileStateStorage;

@Service(StateService.PROFILE)
@RequiredArgsConstructor
public class ProfileService implements StateService {
    private final ProfileSender profileSender;
    private final ProfileStateStorage profileStateStorage;
    private final ProfileUpdateService profileUpdateService;
    private final ChangeAccountActivityService changeAccountActivityService;

    @Override
    public void doWork(Message message) {
        if (!profileStateStorage.contains(message.getChatId())) {
            profileStateStorage.save(message.getChatId(), ProfileState.PROFILE);
            profileSender.sendProfile(message);
            return;
        }
        if (message.hasText()) {
            if (message.getText().equals(Button.startProfile) || message.getText().equals(Button.stopProfile)) {
                profileStateStorage.save(message.getChatId(), ProfileState.VISABILITY);
                changeAccountActivityService.changeActivity(message);
                return;
            }
            if (message.getText().equals(Button.updateProfile)) {
                profileStateStorage.save(message.getChatId(), ProfileState.UPDATE);
                profileUpdateService.updateProfile(message);
                return;
            }
        }
        if (profileStateStorage.get(message.getChatId()).equals(ProfileState.UPDATE)) {
            profileStateStorage.save(message.getChatId(), ProfileState.UPDATE);
            profileUpdateService.updateProfile(message);
        }
    }
}