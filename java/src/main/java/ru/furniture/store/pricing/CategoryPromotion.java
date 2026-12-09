package ru.furniture.store.pricing;

import java.math.BigDecimal;
import java.time.LocalDate;

import ru.furniture.store.model.Product;

/** Акция: скидка на товары одной категории в период действия (границы включительно). */
public final class CategoryPromotion extends Discount {
    private final String name;
    private final String category;
    private final LocalDate start;
    private final LocalDate end;

    public CategoryPromotion(String code, String name, String category, BigDecimal percent,
                             LocalDate start, LocalDate end) {
        super(code, percent);
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("Акция " + code + " заканчивается раньше начала");
        }
        this.name = name;
        this.category = category;
        this.start = start;
        this.end = end;
    }

    public String getName() { return name; }

    public boolean isActive(LocalDate day) {
        return !day.isBefore(start) && !day.isAfter(end);
    }

    @Override
    public boolean appliesTo(Product product, LocalDate day) {
        return product.getCategory().equals(category) && isActive(day);
    }
}
