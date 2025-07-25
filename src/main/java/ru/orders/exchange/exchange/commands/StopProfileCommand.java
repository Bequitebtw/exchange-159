package ru.orders.exchange.exchange.commands;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.orders.exchange.exchange.model.User;
import ru.orders.exchange.exchange.repository.UserRepository;
import ru.orders.exchange.exchange.service.MessageUtils;

@RequiredArgsConstructor
@Transactional
@Service(Command.STOP)
public class StopProfileCommand implements Command {
    private final MessageUtils messageUtils;
    private final UserRepository userRepository;
    private final ProfileCommand profileCommand;

    @Override
    public void execute(Message message) {
        User user = userRepository.findById(message.getChatId()).orElseGet(null);
        boolean isEnabled = user.getEnabled();
        if (isEnabled) {
            messageUtils.sendMessage(message.getChatId(), "Ваш профиль больше не в поиске!");
        } else {
            messageUtils.sendMessage(message.getChatId(), "Ваш профиль снова в поиске!");
        }
        user.setEnabled(!isEnabled);
        userRepository.save(user);
        profileCommand.execute(message);
    }
}
