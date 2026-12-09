package ru.furniture.store.selection;

import ru.furniture.store.model.Dimensions.Dimension;
import ru.furniture.store.model.Product;

/** Габарит товара по одному измерению не превышает предела (размер помещения). */
public final class MaxSizeCriterion implements Criterion {
    private final Dimension dimension;
    private final int limitMm;

    public MaxSizeCriterion(Dimension dimension, int limitMm) {
        this.dimension = dimension;
        this.limitMm = limitMm;
    }

    @Override
    public boolean test(Product product) {
        return product.getDimensions().get(dimension) <= limitMm;
    }

    @Override
    public String describe() {
        return dimension.title() + " ≤ " + limitMm + " мм";
    }
}
