package ru.furniture.store.pricing;

import java.math.BigDecimal;

/** Доставка: тариф зоны плюс километры сверх последней зоны; бесплатно от порога. */
public final class DeliveryService extends AdditionalService {

    public DeliveryService() {
        super("Доставка");
    }

    @Override
    public String getTitle(PricingContext ctx) {
        if (ctx.delivery() == null) {
            return "Доставка (самовывоз)";
        }
        return "Доставка (зона " + ctx.tariffs().zoneFor(ctx.delivery().distanceKm()).zone().code() + ")";
    }

    @Override
    protected boolean isApplicable(PricingContext ctx) {
        return ctx.netTotal().compareTo(ctx.tariffs().getFreeDeliveryFrom()) < 0;
    }

    @Override
    protected BigDecimal calculate(PricingContext ctx) {
        Tariffs.ZoneMatch m = ctx.tariffs().zoneFor(ctx.delivery().distanceKm());
        return m.zone().price().add(ctx.tariffs().getExtraKmPrice().multiply(BigDecimal.valueOf(m.extraKm())));
    }
}
