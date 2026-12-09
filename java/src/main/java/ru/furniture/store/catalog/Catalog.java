package ru.furniture.store.catalog;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import ru.furniture.store.model.Product;

/**
 * Каталог товаров с двумя индексами: по артикулу (поиск за O(1))
 * и по категории (подбор просматривает только товары нужной категории).
 */
public final class Catalog {
    private final Map<String, Product> byArticle = new LinkedHashMap<>();
    private final Map<String, List<Product>> byCategory = new HashMap<>();

    public Catalog(Collection<Product> products) {
        for (Product p : products) {
            if (byArticle.putIfAbsent(p.getArticle(), p) != null) {
                throw new IllegalArgumentException("Повторяющийся артикул " + p.getArticle());
            }
            byCategory.computeIfAbsent(p.getCategory(), k -> new ArrayList<>()).add(p);
        }
    }

    public Optional<Product> find(String article) {
        return Optional.ofNullable(byArticle.get(article));
    }

    /** Товар по артикулу; неизвестный артикул — исключение. */
    public Product get(String article) {
        return find(article).orElseThrow(
            () -> new IllegalArgumentException("Неизвестный артикул: " + article));
    }

    public Collection<Product> all() {
        return Collections.unmodifiableCollection(byArticle.values());
    }

    public List<Product> byCategory(String category) {
        return byCategory.getOrDefault(category, List.of());
    }

    public int size() {
        return byArticle.size();
    }
}
