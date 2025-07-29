package ru.orders.exchange.steps;

import lombok.Getter;

//Шаги заполнения профиля по новой
@Getter
public enum ProfileUpdateStep {
    NAME("Как вас зовут?"),
    YEARS("Сколько вам лет?"),
    CITY("В каком городе вы проживаете?");
    private final String prompt;

    ProfileUpdateStep(String prompt) {
        this.prompt = prompt;
    }

    ProfileUpdateStep next() {
        return values().length > ordinal() + 1 ? values()[ordinal() + 1] : null;
    }
}