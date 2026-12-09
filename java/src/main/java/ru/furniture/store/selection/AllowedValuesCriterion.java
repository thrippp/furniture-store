package ru.furniture.store.selection;

import java.util.Set;
import java.util.function.Function;

import ru.furniture.store.model.Product;

/**
 * Значение свойства товара входит в список допустимых.
 * Наследники задают свойство: цвет или материал.
 */
public abstract class AllowedValuesCriterion implements Criterion {
    private final Set<String> allowed;
    private final String title;
    private final Function<Product, String> property;

    protected AllowedValuesCriterion(String title, Set<String> allowed,
                                     Function<Product, String> property) {
        this.title = title;
        this.allowed = Set.copyOf(allowed);
        this.property = property;
    }

    @Override
    public boolean test(Product product) {
        return allowed.contains(property.apply(product));
    }

    @Override
    public String describe() {
        return title + " ∈ " + allowed;
    }
}
