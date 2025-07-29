package ru.orders.exchange.exception;

import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.orders.exchange.sender.MessageSender;

@RestControllerAdvice(basePackages = "ru.orders.exchange")
@RequiredArgsConstructor
public class ExceptionHandlerController {
    private final MessageSender messageUtils;

    @Async
    @EventListener
    @ExceptionHandler(UserNotFoundException.class)
    public void handleUserNotFound(UserNotFoundException ex) {
        messageUtils.sendMessage(ex.getUserId(), "У нас ошибка, попробуйте ввести /menu или нажать домик, я надеюсь все починится само)");
    }


    @Async
    @EventListener
    @ExceptionHandler(CategoryNotFoundException.class)
    public void handleCategoryNotFound(CategoryNotFoundException ex) {
        messageUtils.sendMessage(ex.getCategoryId(), "У нас ошибка, попробуйте ввести /menu или нажать домик, я надеюсь все починится само)");
    }

    @Async
    @EventListener
    @ExceptionHandler(ItemNotFoundException.class)
    public void handleItemNotFound(ItemNotFoundException ex) {
        messageUtils.sendMessage(ex.getItemId(), "У нас ошибка, попробуйте ввести /menu или нажать домик, я надеюсь все починится само)");
    }

    @Async
    @EventListener
    @ExceptionHandler(ImageNotFoundException.class)
    public void handleImageNotFound(ImageNotFoundException ex) {
        messageUtils.sendMessage(ex.getImageId(), "У нас ошибка, попробуйте ввести /menu или нажать домик, я надеюсь все починится само)");
    }
}