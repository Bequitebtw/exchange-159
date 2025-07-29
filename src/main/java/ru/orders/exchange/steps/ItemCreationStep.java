package ru.orders.exchange.steps;

import lombok.Getter;

@Getter
public enum ItemCreationStep {
    MAIN("asjidjioasda"),
    NAME("Название вашей вещи"),
    CATEGORY("Какая категория?"),
    DESCRIPTION("Расскажите немного о ней(бренд,качество,размер)"),
    GENDER("Кто носит такие вещи?"),
    PRICE("Сколько она стоит?"),
    PHOTO("Отправьте фото вашей вещи");
    private String prompt;

    ItemCreationStep(String prompt) {
        this.prompt = prompt;
    }


    ItemCreationStep next() {
        return values().length > ordinal() + 1 ? values()[ordinal() + 1] : null;
    }
}