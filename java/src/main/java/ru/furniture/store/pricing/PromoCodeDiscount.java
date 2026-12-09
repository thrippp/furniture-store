package ru.furniture.store.pricing;

import java.math.BigDecimal;
import java.time.LocalDate;

import ru.furniture.store.model.Product;

/** Скидка по промокоду: действует на все товары заказа. */
public final class PromoCodeDiscount extends Discount {

    public PromoCodeDiscount(String code, BigDecimal percent) {
        super(code, percent);
    }

    @Override
    public boolean appliesTo(Product product, LocalDate day) {
        return true;
    }
}
