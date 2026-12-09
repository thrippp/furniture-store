package ru.furniture.store.delivery;

import java.time.LocalDate;

/** Назначенный день доставки и бригада. */
public record DeliverySlot(LocalDate date, String crewCode) {
}
