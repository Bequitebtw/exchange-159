package ru.orders.exchange.exception;

import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.orders.exchange.utils.MessageUtils;

@RestControllerAdvice(basePackages = "ru.orders.exchange")
@RequiredArgsConstructor
public class ExceptionHandlerController {
    private final MessageUtils messageUtils;

    @Async
    @EventListener
    @ExceptionHandler(UserNotFoundException.class)
    public void handleUserNotFound(UserNotFoundException ex) {
        messageUtils.sendMessage(ex.getUserId(), "❌ Пользователь не найден. Используйте /start для регистрации");
    }

}