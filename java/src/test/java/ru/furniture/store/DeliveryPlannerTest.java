package ru.furniture.store;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ru.furniture.store.delivery.DeliveryPlanner;
import ru.furniture.store.delivery.DeliverySlot;
import ru.furniture.store.storage.StoreData;

class DeliveryPlannerTest {
    private DeliveryPlanner planner;

    @BeforeEach
    void setUp() {
        StoreData data = TestData.load();
        planner = new DeliveryPlanner(data.crews(), data.daysOff(), 30);
        data.bookings().forEach(b -> planner.addBooking(b.date(), b.crewCode(), b.count()));
    }

    @Test
    @DisplayName("TC-21: 04.11 выходной, 05.11 занято, 06.11 свободна BR-2")
    void skipDayOffAndFullDays() {
        DeliverySlot slot = planner.plan(LocalDate.of(2026, 11, 4), "Z2").orElseThrow();
        assertEquals(new DeliverySlot(LocalDate.of(2026, 11, 6), "BR-2"), slot);
        assertEquals(2, planner.booked(LocalDate.of(2026, 11, 6), "BR-2"));
    }

    @Test
    @DisplayName("TC-22: зону Z3 обслуживает только BR-2")
    void zoneServedByOneCrew() {
        assertEquals("BR-2", planner.plan(LocalDate.of(2026, 11, 8), "Z3").orElseThrow().crewCode());
    }

    @Test
    @DisplayName("TC-23: шестой заказ на день уходит на следующий день")
    void capacityIsRespected() {
        LocalDate day = LocalDate.of(2026, 11, 9);
        List<LocalDate> dates = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            dates.add(planner.plan(day, "Z1").orElseThrow().date());
        }
        assertEquals(5, dates.stream().filter(day::equals).count());
        assertEquals(LocalDate.of(2026, 11, 10), dates.get(5));
    }

    @Test
    @DisplayName("TC-24: зону никто не обслуживает — слот не найден")
    void noCrewForZone() {
        assertTrue(planner.plan(LocalDate.of(2026, 11, 9), "Z9").isEmpty());
    }
}
