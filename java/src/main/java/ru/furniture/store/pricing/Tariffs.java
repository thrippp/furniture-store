package ru.furniture.store.pricing;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/** Тарифы магазина: зоны доставки, подъем, сборка, акции и промокоды. */
public final class Tariffs {
    private final List<DeliveryZone> zones;
    private final BigDecimal extraKmPrice;
    private final BigDecimal freeDeliveryFrom;
    private final BigDecimal liftFloorItemPrice;
    private final BigDecimal liftElevatorItemPrice;
    private final BigDecimal assemblyRate;
    private final BigDecimal assemblyMin;
    private final List<CategoryPromotion> promotions;
    private final Map<String, PromoCodeDiscount> promoCodes;

    public Tariffs(List<DeliveryZone> zones, BigDecimal extraKmPrice, BigDecimal freeDeliveryFrom,
                   BigDecimal liftFloorItemPrice, BigDecimal liftElevatorItemPrice,
                   BigDecimal assemblyRate, BigDecimal assemblyMin,
                   List<CategoryPromotion> promotions, List<PromoCodeDiscount> promoCodes) {
        if (zones.isEmpty()) {
            throw new IllegalArgumentException("Не заданы зоны доставки");
        }
        this.zones = zones.stream().sorted(Comparator.comparingDouble(DeliveryZone::maxKm)).toList();
        this.extraKmPrice = extraKmPrice;
        this.freeDeliveryFrom = freeDeliveryFrom;
        this.liftFloorItemPrice = liftFloorItemPrice;
        this.liftElevatorItemPrice = liftElevatorItemPrice;
        this.assemblyRate = assemblyRate;
        this.assemblyMin = assemblyMin;
        this.promotions = List.copyOf(promotions);
        this.promoCodes = promoCodes.stream()
            .collect(Collectors.toUnmodifiableMap(p -> normalize(p.getCode()), p -> p));
    }

    private static String normalize(String code) {
        return code.strip().toUpperCase(Locale.ROOT);
    }

    /** Скидка по промокоду; пустой код — пусто, неизвестный — исключение. */
    public Optional<PromoCodeDiscount> promoCode(String code) {
        if (code == null || code.isBlank()) {
            return Optional.empty();
        }
        PromoCodeDiscount d = promoCodes.get(normalize(code));
        if (d == null) {
            throw new IllegalArgumentException("Неизвестный промокод: " + code.strip());
        }
        return Optional.of(d);
    }

    /** Зона по расстоянию и число километров сверх последней зоны. */
    public ZoneMatch zoneFor(double distanceKm) {
        for (DeliveryZone z : zones) {
            if (distanceKm <= z.maxKm()) {
                return new ZoneMatch(z, 0);
            }
        }
        DeliveryZone last = zones.get(zones.size() - 1);
        return new ZoneMatch(last, (int) Math.ceil(distanceKm - last.maxKm()));
    }

    public List<CategoryPromotion> getPromotions() { return promotions; }
    public BigDecimal getExtraKmPrice() { return extraKmPrice; }
    public BigDecimal getFreeDeliveryFrom() { return freeDeliveryFrom; }
    public BigDecimal getLiftFloorItemPrice() { return liftFloorItemPrice; }
    public BigDecimal getLiftElevatorItemPrice() { return liftElevatorItemPrice; }
    public BigDecimal getAssemblyRate() { return assemblyRate; }
    public BigDecimal getAssemblyMin() { return assemblyMin; }

    /** Найденная зона доставки. */
    public record ZoneMatch(DeliveryZone zone, int extraKm) {
    }
}
