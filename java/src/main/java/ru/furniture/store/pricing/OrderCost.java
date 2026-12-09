package ru.furniture.store.pricing;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/** Стоимость заказа: позиции, итоги по товарам, услуги и сумма к оплате. */
public record OrderCost(List<PricedLine> lines, BigDecimal goodsTotal, BigDecimal discountTotal,
                        String zoneCode, Map<String, BigDecimal> services) {

    public BigDecimal netTotal() {
        return goodsTotal.subtract(discountTotal);
    }

    public BigDecimal total() {
        return services.values().stream().reduce(netTotal(), BigDecimal::add);
    }
}
