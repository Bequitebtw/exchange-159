package ru.orders.exchange.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class ImageNotFoundException extends RuntimeException{
    private final Long imageId;
}
