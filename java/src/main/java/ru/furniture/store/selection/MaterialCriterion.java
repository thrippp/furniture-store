package ru.furniture.store.selection;

import java.util.Set;

import ru.furniture.store.model.Product;

/** Материал товара — один из допустимых. */
public final class MaterialCriterion extends AllowedValuesCriterion {

    public MaterialCriterion(Set<String> materials) {
        super("материал", materials, Product::getMaterial);
    }
}
