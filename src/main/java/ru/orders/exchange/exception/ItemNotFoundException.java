package ru.orders.exchange.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class ItemNotFoundException extends RuntimeException {
    private final Long itemId;
}
