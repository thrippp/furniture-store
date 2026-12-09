package ru.furniture.store.delivery;

import java.util.Set;

/** Бригада доставки и сборки: обслуживаемые зоны и вместимость (заказов в день). */
public record Crew(String code, String name, Set<String> zones, int capacity) {

    public Crew {
        zones = Set.copyOf(zones);
        if (capacity <= 0) {
            throw new IllegalArgumentException("Вместимость бригады должна быть положительной: " + code);
        }
    }

    public boolean serves(String zoneCode) {
        return zones.contains(zoneCode);
    }
}
