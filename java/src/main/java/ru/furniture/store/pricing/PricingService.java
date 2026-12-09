package ru.furniture.store.pricing;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import ru.furniture.store.catalog.Catalog;
import ru.furniture.store.model.DeliveryRequest;
import ru.furniture.store.model.OrderLine;
import ru.furniture.store.model.Product;

/**
 * Алгоритм 3. Расчет стоимости заказа (операция A22).
 * Скидка на позицию — наибольшая из применимых (не суммируются);
 * услуги рассчитываются полиморфно через список AdditionalService.
 */
public final class PricingService {
    private final Catalog catalog;
    private final Tariffs tariffs;
    private final List<AdditionalService> services;

    public PricingService(Catalog catalog, Tariffs tariffs) {
        this(catalog, tariffs, List.of(new DeliveryService(), new LiftingService(), new AssemblyService()));
    }

    public PricingService(Catalog catalog, Tariffs tariffs, List<AdditionalService> services) {
        this.catalog = catalog;
        this.tariffs = tariffs;
        this.services = List.copyOf(services);
    }

    /** Наибольшая скидка на товар, %. */
    public BigDecimal bestDiscount(Product product, Optional<PromoCodeDiscount> promo, LocalDate day) {
        BigDecimal best = promo.map(Discount::getPercent).orElse(BigDecimal.ZERO);
        for (CategoryPromotion p : tariffs.getPromotions()) {
            if (p.appliesTo(product, day)) {
                best = best.max(p.getPercent());
            }
        }
        return best;
    }

    public OrderCost calculate(List<OrderLine> lines, DeliveryRequest delivery, String promoCode,
                               LocalDate day) {
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("Заказ не содержит позиций");
        }
        Optional<PromoCodeDiscount> promo = tariffs.promoCode(promoCode);
        List<PricedLine> priced = new ArrayList<>();
        BigDecimal goods = BigDecimal.ZERO;
        BigDecimal discount = BigDecimal.ZERO;
        for (OrderLine line : lines) {
            Product product = catalog.get(line.article());
            BigDecimal percent = bestDiscount(product, promo, day);
            BigDecimal amount = Money.round(product.getPrice().multiply(BigDecimal.valueOf(line.quantity())));
            BigDecimal lineDiscount = Money.percent(amount, percent);
            priced.add(new PricedLine(product, line.quantity(), percent, amount, lineDiscount));
            goods = goods.add(amount);
            discount = discount.add(lineDiscount);
        }
        PricingContext ctx = new PricingContext(priced, delivery, tariffs);
        Map<String, BigDecimal> costs = new LinkedHashMap<>();
        for (AdditionalService s : services) {
            costs.put(s.getTitle(ctx), s.price(ctx));
        }
        String zone = delivery == null ? null : tariffs.zoneFor(delivery.distanceKm()).zone().code();
        return new OrderCost(priced, goods, discount, zone, costs);
    }
}
