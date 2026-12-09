package ru.furniture.store.selection;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import ru.furniture.store.model.Dimensions.Dimension;
import ru.furniture.store.model.Product;

/** Запрос на подбор: набор критериев, задаваемых продавцом по словам покупателя. */
public final class SelectionQuery {
    private final List<Criterion> criteria = new ArrayList<>();

    public SelectionQuery category(String category) {
        criteria.add(new CategoryCriterion(category));
        return this;
    }

    public SelectionQuery maxSize(Dimension dimension, int limitMm) {
        criteria.add(new MaxSizeCriterion(dimension, limitMm));
        return this;
    }

    public SelectionQuery budget(long rubles) {
        criteria.add(new BudgetCriterion(BigDecimal.valueOf(rubles)));
        return this;
    }

    public SelectionQuery colors(String... colors) {
        criteria.add(new ColorCriterion(Set.of(colors)));
        return this;
    }

    public SelectionQuery materials(String... materials) {
        criteria.add(new MaterialCriterion(Set.of(materials)));
        return this;
    }

    public SelectionQuery add(Criterion criterion) {
        criteria.add(criterion);
        return this;
    }

    /** Категория, если она задана, — для поиска по индексу категорий. */
    public Optional<String> category() {
        return criteria.stream()
            .filter(CategoryCriterion.class::isInstance)
            .map(c -> ((CategoryCriterion) c).getCategory())
            .findFirst();
    }

    public boolean matches(Product product) {
        for (Criterion c : criteria) {
            if (!c.test(product)) {
                return false;
            }
        }
        return true;
    }

    public List<Criterion> criteria() {
        return Collections.unmodifiableList(criteria);
    }

    @Override
    public String toString() {
        return criteria.stream().map(Criterion::describe).collect(Collectors.joining("; "));
    }
}
