package ru.orders.exchange.steps;

import lombok.Getter;

@Getter
public enum ItemUpdateStep {
    MAIN,
    NAME,
    CATEGORY,
    DESCRIPTION,
    GENDER,
    PRICE,
    PHOTO,
    DELETE
}