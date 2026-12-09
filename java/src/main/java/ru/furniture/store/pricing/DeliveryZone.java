package ru.furniture.store.pricing;

import java.math.BigDecimal;

/** Зона доставки: граница расстояния от ТЦ и тариф. */
public record DeliveryZone(String code, String name, double maxKm, BigDecimal price) {
}
