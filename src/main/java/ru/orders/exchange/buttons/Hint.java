package ru.orders.exchange.buttons;

public class Hint {
    public static final String profileHint = String.format("%s - Профиль\n" +
            "%s - Гардероб\n" +
            "%s - Начать поиск\n" +
            "%s - Оставить отзыв", Button.myProfile, Button.myClothes, Button.search, Button.review);

    public static final String itemHint = String.format("%s - Переименовать вещь\n" +
            "%s - Изменить фото\n" +
            "%s - Редактировать описание\n" +
            "%s - Пол\n" +
            "%s - Обновить цену\n" +
            "%s - Изменить категорию", Button.changeName, Button.changePhoto, Button.changeDescription, Button.changeGender, Button.changePrice, Button.changeCategory);

}
