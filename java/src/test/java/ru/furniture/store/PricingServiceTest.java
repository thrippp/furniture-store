package ru.furniture.store;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ru.furniture.store.catalog.Catalog;
import ru.furniture.store.model.DeliveryRequest;
import ru.furniture.store.model.Dimensions;
import ru.furniture.store.model.OrderLine;
import ru.furniture.store.model.Product;
import ru.furniture.store.pricing.OrderCost;
import ru.furniture.store.pricing.PricingService;
import ru.furniture.store.storage.StoreData;

class PricingServiceTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 3);
    private static final DeliveryRequest NEAR_GROUND = new DeliveryRequest(5, 1, false, true);
    private StoreData data;
    private PricingService service;

    @BeforeEach
    void setUp() {
        data = TestData.load();
        service = new PricingService(data.catalog(), data.tariffs());
    }

    private static BigDecimal rub(String value) {
        return new BigDecimal(value);
    }

    private static void assertMoney(String expected, BigDecimal actual) {
        assertEquals(0, rub(expected).compareTo(actual), () -> "ожидалось " + expected + ", получено " + actual);
    }

    @Test
    @DisplayName("TC-11: контрольный пример — итог 121 699,75 руб.")
    void demoOrder() {
        OrderCost c = service.calculate(List.of(new OrderLine("SF-101", 1), new OrderLine("WD-301", 1),
            new OrderLine("CH-501", 4)), new DeliveryRequest(18, 7, true, true), "TC10", TODAY);
        assertMoney("107896.50", c.netTotal());
        assertMoney("1990", c.services().get("Доставка (зона Z2)"));
        assertMoney("3000", c.services().get("Подъем на этаж"));
        assertMoney("8813.25", c.services().get("Сборка"));
        assertMoney("121699.75", c.total());
    }

    @Test
    @DisplayName("TC-12: из акции 15 % и промокода 10 % берется большая скидка")
    void bestDiscountNotSummed() {
        Product sofa = data.catalog().get("SF-101");
        var promo = data.tariffs().promoCode("TC10");
        assertMoney("15", service.bestDiscount(sofa, promo, TODAY));
        assertMoney("10", service.bestDiscount(sofa, promo, LocalDate.of(2026, 12, 1)));
    }

    @Test
    @DisplayName("TC-13: акция действует в первый и последний день периода")
    void promotionPeriodInclusive() {
        Product sofa = data.catalog().get("SF-101");
        assertMoney("15", service.bestDiscount(sofa, Optional.empty(), LocalDate.of(2026, 10, 1)));
        assertMoney("15", service.bestDiscount(sofa, Optional.empty(), LocalDate.of(2026, 11, 30)));
        assertMoney("0", service.bestDiscount(sofa, Optional.empty(), LocalDate.of(2026, 9, 30)));
    }

    @Test
    @DisplayName("TC-14: 10 км — Z1, 10,5 км — Z2, 53,2 км — Z3 + 4 км")
    void zoneBoundaries() {
        assertEquals("Z1", data.tariffs().zoneFor(10).zone().code());
        assertEquals("Z2", data.tariffs().zoneFor(10.5).zone().code());
        assertEquals("Z3", data.tariffs().zoneFor(53.2).zone().code());
        assertEquals(4, data.tariffs().zoneFor(53.2).extraKm());
    }

    @Test
    @DisplayName("TC-15: от 150 000 руб. со скидкой доставка бесплатна")
    void freeDelivery() {
        OrderCost c = service.calculate(List.of(new OrderLine("SF-102", 3)),
            new DeliveryRequest(5, 1, false, false), null, TODAY);
        assertTrue(c.netTotal().compareTo(rub("150000")) >= 0);
        assertMoney("0", c.services().get("Доставка (зона Z1)"));
    }

    @Test
    @DisplayName("TC-16: без лифта: 250 руб. x (этаж - 1) x число предметов")
    void liftingWithoutElevator() {
        OrderCost c = service.calculate(List.of(new OrderLine("CH-501", 2)),
            new DeliveryRequest(5, 5, false, false), null, TODAY);
        assertMoney("2000", c.services().get("Подъем на этаж"));
    }

    @Test
    @DisplayName("TC-17: сборка дешевле минимума — берется минимум 1 500 руб.")
    void assemblyMinimum() {
        OrderCost c = service.calculate(List.of(new OrderLine("TB-402", 1)), NEAR_GROUND, null, TODAY);
        assertMoney("1500", c.services().get("Сборка"));
    }

    @Test
    @DisplayName("TC-18: сборка 10 % от 15 206,65 = 1 520,665 -> 1 520,67 руб.")
    void halfKopeckRoundsUp() {
        List<Product> products = new ArrayList<>(data.catalog().all());
        products.add(new Product("TS-999", "Тестовый шкаф", "Шкафы", "SUP-3", "ЛДСП", "белый",
            new Dimensions(1000, 500, 2000), rub("16007"), true));
        PricingService s = new PricingService(new Catalog(products), data.tariffs());
        OrderCost c = s.calculate(List.of(new OrderLine("TS-999", 1)), NEAR_GROUND, "WELCOME5", TODAY);
        assertMoney("15206.65", c.netTotal());
        assertMoney("1520.67", c.services().get("Сборка"));
    }

    @Test
    @DisplayName("TC-19: неизвестный артикул в расчете — ошибка")
    void unknownArticle() {
        assertThrows(IllegalArgumentException.class,
            () -> service.calculate(List.of(new OrderLine("XX-000", 1)), null, null, TODAY));
    }

    @Test
    @DisplayName("TC-20: промокод без учета регистра; неизвестный — ошибка")
    void promoCodeCaseAndUnknown() {
        List<OrderLine> lines = List.of(new OrderLine("TB-402", 1));
        assertMoney("999", service.calculate(lines, null, " tc10 ", TODAY).discountTotal());
        assertThrows(IllegalArgumentException.class, () -> service.calculate(lines, null, "TC100", TODAY));
    }

    @Test
    @DisplayName("TC-30: отрицательное расстояние доставки — ошибка ввода")
    void negativeDistance() {
        assertThrows(IllegalArgumentException.class, () -> new DeliveryRequest(-1, 1, false, false));
    }
}
