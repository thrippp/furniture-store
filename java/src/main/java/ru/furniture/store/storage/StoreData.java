package ru.furniture.store.storage;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

import ru.furniture.store.catalog.Catalog;
import ru.furniture.store.delivery.Crew;
import ru.furniture.store.model.Supplier;
import ru.furniture.store.model.Warehouse;
import ru.furniture.store.pricing.Tariffs;
import ru.furniture.store.reservation.StockLedger;

/** Все справочные данные магазина, загруженные из JSON. */
public record StoreData(Catalog catalog, List<Warehouse> warehouses, Map<String, Supplier> suppliers,
                        StockLedger stock, Tariffs tariffs, List<Crew> crews,
                        List<Booking> bookings, Set<LocalDate> daysOff) {

    /** Уже принятые заказы бригады на дату. */
    public record Booking(LocalDate date, String crewCode, int count) {
    }
}
