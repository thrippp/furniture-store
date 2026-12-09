package ru.furniture.store;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import ru.furniture.store.delivery.DeliveryPlanner;
import ru.furniture.store.delivery.DeliverySlot;
import ru.furniture.store.model.Customer;
import ru.furniture.store.model.DeliveryRequest;
import ru.furniture.store.model.Dimensions.Dimension;
import ru.furniture.store.model.OrderLine;
import ru.furniture.store.model.Product;
import ru.furniture.store.order.Order;
import ru.furniture.store.order.OrderFormPrinter;
import ru.furniture.store.pricing.OrderCost;
import ru.furniture.store.pricing.PricingService;
import ru.furniture.store.reservation.ReservationResult;
import ru.furniture.store.reservation.ReservationService;
import ru.furniture.store.selection.SelectionQuery;
import ru.furniture.store.selection.SelectionService;
import ru.furniture.store.storage.DataLoader;
import ru.furniture.store.storage.StoreData;

/**
 * Демонстрация объектно-ориентированной реализации: тот же сценарий
 * обслуживания покупателя, что и в процедурной версии (src/main.py).
 * Запуск: java -jar target/furniture-store-1.0.jar [каталог данных]
 */
public final class App {
    /** Фиксированная дата делает пример воспроизводимым. */
    static final LocalDate TODAY = LocalDate.of(2026, 11, 3);

    private App() {
    }

    public static void main(String[] args) {
        Path dataDir = Path.of(args.length > 0 ? args[0] : "../data");
        StoreData data = new DataLoader(dataDir).load();
        OrderFormPrinter out = new OrderFormPrinter();

        // A1. Серый диван шириной до 2,3 м и не дороже 60 000 руб.
        SelectionQuery query = new SelectionQuery().category("Диваны")
            .maxSize(Dimension.WIDTH, 2300).budget(60_000).colors("серый");
        List<Product> found = new SelectionService(data.catalog()).select(query);
        System.out.println(out.header("A1. Подбор мебели по параметрам покупателя"));
        System.out.println("Критерии: " + query);
        System.out.println(out.selection(found));

        List<OrderLine> lines = List.of(new OrderLine("SF-101", 1), new OrderLine("WD-301", 1),
            new OrderLine("CH-501", 4));

        // A21. Проверка наличия и резервирование.
        ReservationService reservation = new ReservationService(data.catalog(), data.stock(),
            data.warehouses(), data.suppliers());
        ReservationResult reserved = reservation.reserve(lines, TODAY);
        System.out.println(out.header("A21. Проверка наличия и резервирование"));
        System.out.println(out.reservations(reserved));
        System.out.println(out.supplierRequests(reserved.supplierRequests()));

        // A22. Расчет стоимости: 18 км, 7 этаж с лифтом, сборка, промокод.
        DeliveryRequest request = new DeliveryRequest(18, 7, true, true);
        OrderCost cost = new PricingService(data.catalog(), data.tariffs())
            .calculate(lines, request, "TC10", TODAY);

        // A23. Дата доставки: не раньше готовности заказа и следующего дня.
        DeliveryPlanner planner = new DeliveryPlanner(data.crews(), data.daysOff(), 30);
        data.bookings().forEach(b -> planner.addBooking(b.date(), b.crewCode(), b.count()));
        LocalDate start = max(reserved.readyDate(TODAY), TODAY.plusDays(1));
        Optional<DeliverySlot> slot = planner.plan(start, cost.zoneCode());

        Order order = new Order("20261103-001", TODAY,
            new Customer("Иванова Мария Сергеевна", "+7 (900) 000-00-00"), "Петров И. А.",
            "г. Москва, ул. Примерная, д. 1, кв. 70", cost, slot);
        System.out.println(out.header("A23. Бланк заказа покупателя"));
        System.out.println(out.orderForm(order));
    }

    private static LocalDate max(LocalDate a, LocalDate b) {
        return a.isAfter(b) ? a : b;
    }
}
