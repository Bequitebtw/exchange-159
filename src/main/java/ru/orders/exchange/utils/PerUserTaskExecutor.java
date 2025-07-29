package ru.orders.exchange.utils;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.*;
import java.util.function.Consumer;

@Component
public class PerUserTaskExecutor {

    // Один executor на пользователя (userId → ExecutorService)
    private final Map<Long, ExecutorService> executors = new ConcurrentHashMap<>();

    // Очистка неактивных пользователей
    private final ScheduledExecutorService cleanupScheduler = Executors.newSingleThreadScheduledExecutor();
    private final Map<Long, ScheduledFuture<?>> cleanupTasks = new ConcurrentHashMap<>();

    // Через сколько минут удалять неактивного пользователя
    private final long CLEANUP_DELAY_MINUTES = 10;

    public <T> void submit(Long userId, Callable<T> task, Consumer<T> onSuccess, Consumer<Throwable> onError) {
        ExecutorService executor = executors.computeIfAbsent(userId, id ->
                Executors.newSingleThreadExecutor());

        // отменяем старую задачу очистки
        ScheduledFuture<?> previousCleanup = cleanupTasks.remove(userId);
        if (previousCleanup != null) previousCleanup.cancel(false);

        // планируем новую
        ScheduledFuture<?> cleanupTask = cleanupScheduler.schedule(() -> {
            executor.shutdownNow();
            executors.remove(userId);
            cleanupTasks.remove(userId);
        }, CLEANUP_DELAY_MINUTES, TimeUnit.MINUTES);
        cleanupTasks.put(userId, cleanupTask);

        // отправляем задачу в Executor
        executor.submit(() -> {
            try {
                T result = task.call();
                if (result != null && onSuccess != null) {
                    onSuccess.accept(result);
                }
            } catch (Throwable e) {
                if (onError != null) {
                    onError.accept(e);
                } else {
                    e.printStackTrace();
                }
            }
        });
    }

    public void submit(Long userId, Runnable task) {
        submit(userId, Executors.callable(task), r -> {}, null);
    }
}
