package ru.furniture.store.pricing;

import java.math.BigDecimal;
import java.util.List;

import ru.furniture.store.model.DeliveryRequest;

/** Данные, по которым услуги рассчитывают свою стоимость. */
public record PricingContext(List<PricedLine> lines, DeliveryRequest delivery, Tariffs tariffs) {

    public BigDecimal netTotal() {
        return lines.stream().map(PricedLine::net).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public int itemsCount() {
        return lines.stream().mapToInt(PricedLine::quantity).sum();
    }

    /** Стоимость со скидкой товаров, требующих сборки. */
    public BigDecimal assemblyBase() {
        return lines.stream()
            .filter(l -> l.product().isAssemblyRequired())
            .map(PricedLine::net)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
