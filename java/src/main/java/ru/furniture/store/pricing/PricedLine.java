package ru.furniture.store.pricing;

import java.math.BigDecimal;

import ru.furniture.store.model.Product;

/** Позиция заказа с ценой, скидкой и суммой со скидкой. */
public record PricedLine(Product product, int quantity, BigDecimal percent,
                         BigDecimal amount, BigDecimal discount) {

    public BigDecimal net() {
        return amount.subtract(discount);
    }
}
