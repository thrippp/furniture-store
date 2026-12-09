package ru.furniture.store.model;

import java.util.Objects;

/** Позиция заказа: артикул и количество. Количество всегда положительно. */
public record OrderLine(String article, int quantity) {

    public OrderLine {
        Objects.requireNonNull(article, "article");
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                "Количество по артикулу " + article + " должно быть положительным: " + quantity);
        }
    }
}
