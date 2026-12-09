package ru.furniture.store.pricing;

import java.math.BigDecimal;

/** Подъем на этаж: с лифтом — за предмет, без лифта — за предмет и этаж выше первого. */
public final class LiftingService extends AdditionalService {

    public LiftingService() {
        super("Подъем на этаж");
    }

    @Override
    protected boolean isApplicable(PricingContext ctx) {
        return ctx.delivery().floor() > 1;
    }

    @Override
    protected BigDecimal calculate(PricingContext ctx) {
        BigDecimal items = BigDecimal.valueOf(ctx.itemsCount());
        if (ctx.delivery().elevator()) {
            return ctx.tariffs().getLiftElevatorItemPrice().multiply(items);
        }
        BigDecimal floors = BigDecimal.valueOf(ctx.delivery().floor() - 1L);
        return ctx.tariffs().getLiftFloorItemPrice().multiply(floors).multiply(items);
    }
}
