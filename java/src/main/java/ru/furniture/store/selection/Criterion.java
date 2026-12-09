package ru.furniture.store.selection;

import ru.furniture.store.model.Product;

/** Критерий подбора мебели. Каждая реализация проверяет одно условие покупателя. */
public interface Criterion {

    boolean test(Product product);

    /** Текстовое описание критерия для вывода продавцу. */
    String describe();
}
