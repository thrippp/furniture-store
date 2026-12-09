package ru.furniture.store;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ru.furniture.store.model.OrderLine;
import ru.furniture.store.reservation.ReservationResult;
import ru.furniture.store.reservation.ReservationService;
import ru.furniture.store.storage.StoreData;

class ReservationServiceTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 3);
    private StoreData data;
    private ReservationService service;

    @BeforeEach
    void setUp() {
        data = TestData.load();
        service = new ReservationService(data.catalog(), data.stock(), data.warehouses(), data.suppliers());
    }

    private int reserved(String wh, String article) {
        return data.stock().find(wh, article).orElseThrow().getReserved();
    }

    @Test
    @DisplayName("TC-06: товар есть на складе магазина — резерв там, готов сегодня")
    void storeFirst() {
        ReservationResult r = service.reserve(List.of(new OrderLine("SF-101", 1)), TODAY);
        assertTrue(r.shortages().isEmpty());
        assertEquals("WH-0", r.reservations().get(0).warehouseCode());
        assertEquals(TODAY, r.reservations().get(0).readyDate());
        assertEquals(1, reserved("WH-0", "SF-101"));
    }

    @Test
    @DisplayName("TC-07: 4 стула = 2 (магазин) + 1 (РЦ) + 1 в заявку поставщику")
    void splitAndShortage() {
        ReservationResult r = service.reserve(List.of(new OrderLine("CH-501", 4)), TODAY);
        assertEquals(List.of(2, 1), r.reservations().stream().map(x -> x.quantity()).toList());
        assertEquals(1, r.shortages().get(0).quantity());
        assertEquals("SUP-4", r.shortages().get(0).supplierCode());
        assertEquals(LocalDate.of(2026, 11, 8), r.readyDate(TODAY));
        assertEquals(List.of("SUP-4"), List.copyOf(r.supplierRequests().keySet()));
    }

    @Test
    @DisplayName("TC-08: уже зарезервированный остаток не выдается повторно")
    void reservedNotFree() {
        ReservationResult r = service.reserve(List.of(new OrderLine("SF-103", 1)), TODAY);
        assertTrue(r.reservations().isEmpty());
        assertEquals(1, r.shortages().get(0).quantity());
    }

    @Test
    @DisplayName("TC-09: количество 0 или меньше — ошибка при создании позиции")
    void nonPositiveQuantity() {
        assertThrows(IllegalArgumentException.class, () -> new OrderLine("SF-101", 0));
        assertThrows(IllegalArgumentException.class, () -> new OrderLine("SF-101", -2));
    }

    @Test
    @DisplayName("TC-10: неизвестный артикул — ошибка, остатки не изменяются")
    void unknownArticleNoSideEffects() {
        assertThrows(IllegalArgumentException.class, () -> service.reserve(
            List.of(new OrderLine("SF-101", 1), new OrderLine("XX-000", 1)), TODAY));
        assertEquals(0, reserved("WH-0", "SF-101"));
    }

    @Test
    @DisplayName("TC-29: заказ без позиций — ошибка ввода")
    void emptyOrder() {
        assertThrows(IllegalArgumentException.class, () -> service.reserve(List.of(), TODAY));
    }
}
