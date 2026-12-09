package ru.furniture.store.pricing;

import java.math.BigDecimal;
import java.time.LocalDate;

import ru.furniture.store.model.Product;

/** Скидка в процентах. Наследники определяют, на какие товары и когда она действует. */
public abstract class Discount {
    private final String code;
    private final BigDecimal percent;

    protected Discount(String code, BigDecimal percent) {
        if (percent.signum() < 0 || percent.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("Скидка должна быть от 0 до 100 %: " + code);
        }
        this.code = code;
        this.percent = percent;
    }

    public String getCode() { return code; }

    public BigDecimal getPercent() { return percent; }

    public abstract boolean appliesTo(Product product, LocalDate day);
}
