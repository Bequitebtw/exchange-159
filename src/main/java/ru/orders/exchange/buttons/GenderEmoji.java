package ru.orders.exchange.buttons;

import ru.orders.exchange.model.Gender;

public class GenderEmoji {
    public final static String man = "\uD83E\uDDD4\uD83C\uDFFC";
    public final static String girl = "\uD83D\uDC71\uD83C\uDFFB\u200D♀\uFE0F";
    public final static String unknown = "\uD83D\uDC6B\uD83C\uDFFC";

    public static Gender parse(String text) {
        if (text.equals(man)) {
            return Gender.MALE;
        }
        if (text.equals(girl)) {
            return Gender.FEMALE;
        }
        if (text.equals(unknown)) {
            return Gender.UNISEX;
        }
        return null;
    }
}
