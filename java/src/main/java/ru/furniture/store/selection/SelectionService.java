package ru.furniture.store.selection;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

import ru.furniture.store.catalog.Catalog;
import ru.furniture.store.model.Product;

/**
 * Алгоритм 1. Подбор мебели по параметрам покупателя (операция A1).
 * Если задана категория, просматриваются только ее товары (индекс категорий);
 * найденные товары сортируются по цене по возрастанию.
 */
public final class SelectionService {
    private final Catalog catalog;

    public SelectionService(Catalog catalog) {
        this.catalog = catalog;
    }

    public List<Product> select(SelectionQuery query) {
        Collection<Product> candidates = query.category()
            .<Collection<Product>>map(catalog::byCategory)
            .orElseGet(catalog::all);
        List<Product> found = new ArrayList<>();
        for (Product p : candidates) {
            if (query.matches(p)) {
                found.add(p);
            }
        }
        found.sort(Comparator.comparing(Product::getPrice).thenComparing(Product::getArticle));
        return found;
    }
}
