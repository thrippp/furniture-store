package ru.furniture.store.pricing;

import java.math.BigDecimal;

/** Сборка: доля от стоимости товаров, требующих сборки, но не меньше минимума. */
public final class AssemblyService extends AdditionalService {

    public AssemblyService() {
        super("Сборка");
    }

    @Override
    protected boolean isApplicable(PricingContext ctx) {
        return ctx.delivery().assembly() && ctx.assemblyBase().signum() > 0;
    }

    @Override
    protected BigDecimal calculate(PricingContext ctx) {
        BigDecimal byRate = Money.round(ctx.assemblyBase().multiply(ctx.tariffs().getAssemblyRate()));
        return byRate.max(ctx.tariffs().getAssemblyMin());
    }
}
