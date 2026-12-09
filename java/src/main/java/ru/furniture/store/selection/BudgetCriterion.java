package ru.furniture.store.selection;

import java.math.BigDecimal;

import ru.furniture.store.model.Product;

/** Цена товара не больше бюджета покупателя. */
public final class BudgetCriterion implements Criterion {
    private final BigDecimal budget;

    public BudgetCriterion(BigDecimal budget) {
        this.budget = budget;
    }

    @Override
    public boolean test(Product product) {
        return product.getPrice().compareTo(budget) <= 0;
    }

    @Override
    public String describe() {
        return "цена ≤ " + budget.toPlainString() + " руб.";
    }
}
