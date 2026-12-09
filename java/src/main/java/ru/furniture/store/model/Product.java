package ru.furniture.store.model;

import java.math.BigDecimal;
import java.util.Objects;

/** Товар (модель мебели) из каталога магазина. */
public final class Product {
    private final String article;
    private final String name;
    private final String category;
    private final String supplierCode;
    private final String material;
    private final String color;
    private final Dimensions dimensions;
    private final BigDecimal price;
    private final boolean assemblyRequired;

    public Product(String article, String name, String category, String supplierCode,
                   String material, String color, Dimensions dimensions,
                   BigDecimal price, boolean assemblyRequired) {
        this.article = Objects.requireNonNull(article, "article");
        this.name = Objects.requireNonNull(name, "name");
        this.category = Objects.requireNonNull(category, "category");
        this.supplierCode = Objects.requireNonNull(supplierCode, "supplierCode");
        this.material = material;
        this.color = color;
        this.dimensions = Objects.requireNonNull(dimensions, "dimensions");
        if (price == null || price.signum() < 0) {
            throw new IllegalArgumentException("Цена товара " + article + " некорректна");
        }
        this.price = price;
        this.assemblyRequired = assemblyRequired;
    }

    public String getArticle() { return article; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getSupplierCode() { return supplierCode; }
    public String getMaterial() { return material; }
    public String getColor() { return color; }
    public Dimensions getDimensions() { return dimensions; }
    public BigDecimal getPrice() { return price; }
    public boolean isAssemblyRequired() { return assemblyRequired; }

    @Override
    public boolean equals(Object o) {
        return o instanceof Product p && article.equals(p.article);
    }

    @Override
    public int hashCode() {
        return article.hashCode();
    }

    @Override
    public String toString() {
        return article + " " + name;
    }
}
