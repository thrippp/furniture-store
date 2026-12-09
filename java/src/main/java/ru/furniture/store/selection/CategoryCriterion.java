package ru.furniture.store.selection;

import ru.furniture.store.model.Product;

/** Товар относится к заданной категории. */
public final class CategoryCriterion implements Criterion {
    private final String category;

    public CategoryCriterion(String category) {
        this.category = category;
    }

    public String getCategory() {
        return category;
    }

    @Override
    public boolean test(Product product) {
        return product.getCategory().equals(category);
    }

    @Override
    public String describe() {
        return "категория = " + category;
    }
}
