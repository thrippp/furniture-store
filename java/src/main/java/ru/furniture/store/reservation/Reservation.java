package ru.furniture.store.reservation;

import java.time.LocalDate;

/** Зарезервированное количество товара на складе и дата готовности к отгрузке. */
public record Reservation(String article, String warehouseCode, int quantity, LocalDate readyDate) {
}
