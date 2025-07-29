package ru.orders.exchange.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class CategoryNotFoundException extends RuntimeException{
    private final Long categoryId;
}
