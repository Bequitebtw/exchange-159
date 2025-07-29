package ru.orders.exchange.steps;

import lombok.Getter;

//Шаги регистрации
@Getter
public enum RegisterStep {
    NAME("Как вас зовут?"),
    YEARS("Сколько вам лет?"),
    CITY("В каком городе вы проживаете?");

    private final String prompt;

    RegisterStep(String prompt) {
        this.prompt = prompt;
    }

    RegisterStep next() {
        return values().length > ordinal() + 1 ? values()[ordinal() + 1] : null;
    }
}