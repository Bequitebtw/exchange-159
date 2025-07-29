package ru.orders.exchange.service.profile;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.orders.exchange.model.User;
import ru.orders.exchange.sender.ProfileSender;
import ru.orders.exchange.storage.cache.UserStorage;
import ru.orders.exchange.transactional.UserTransactionalService;
import ru.orders.exchange.sender.MessageSender;

@RequiredArgsConstructor
@Transactional
@Service
public class ChangeAccountActivityService {
    private final MessageSender messageUtils;
    private final UserTransactionalService userTransactionalService;
    private final ProfileSender profileSender;
    private final UserStorage userStorage;

    @Transactional
    public void changeActivity(Message message) {
        User user = userTransactionalService.findById(message.getChatId());
        boolean isEnabled = user.getEnabled();
        if (isEnabled) {
            messageUtils.sendMessage(message.getChatId(), "Ваш профиль больше не в поиске!");
        } else {
            messageUtils.sendMessage(message.getChatId(), "Ваш профиль снова в поиске!");
        }
        user.setEnabled(!isEnabled);
        userTransactionalService.save(user);
        userStorage.save(message.getChatId(), user);
        profileSender.sendProfile(message);
    }
}
