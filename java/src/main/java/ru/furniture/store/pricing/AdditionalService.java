package ru.furniture.store.pricing;

import java.math.BigDecimal;

/**
 * Дополнительная услуга к заказу. Шаблонный метод price() отсекает
 * неприменимые услуги и округляет результат; наследники задают только формулу.
 */
public abstract class AdditionalService {
    private final String title;

    protected AdditionalService(String title) {
        this.title = title;
    }

    public String getTitle(PricingContext ctx) {
        return title;
    }

    public final BigDecimal price(PricingContext ctx) {
        if (ctx.delivery() == null || !isApplicable(ctx)) {
            return Money.rub(0);
        }
        return Money.round(calculate(ctx));
    }

    protected abstract boolean isApplicable(PricingContext ctx);

    protected abstract BigDecimal calculate(PricingContext ctx);
}
