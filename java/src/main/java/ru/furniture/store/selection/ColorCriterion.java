package ru.furniture.store.selection;

import java.util.Set;

import ru.furniture.store.model.Product;

/** Цвет товара — один из допустимых. */
public final class ColorCriterion extends AllowedValuesCriterion {

    public ColorCriterion(Set<String> colors) {
        super("цвет", colors, Product::getColor);
    }
}
