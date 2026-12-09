package ru.furniture.store.reservation;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import ru.furniture.store.catalog.Catalog;
import ru.furniture.store.model.OrderLine;
import ru.furniture.store.model.Product;
import ru.furniture.store.model.StockItem;
import ru.furniture.store.model.Supplier;
import ru.furniture.store.model.Warehouse;

/**
 * Алгоритм 2. Проверка наличия и резервирование на складах (операция A21).
 * Склады просматриваются по приоритету; недостающее количество попадает
 * в заявку поставщику. Сложность O(m·w) при индексе остатков, построенном за O(s).
 */
public final class ReservationService {
    private final Catalog catalog;
    private final StockLedger ledger;
    private final List<Warehouse> warehouses;
    private final Map<String, Supplier> suppliers;

    public ReservationService(Catalog catalog, StockLedger ledger,
                              List<Warehouse> warehouses, Map<String, Supplier> suppliers) {
        this.catalog = catalog;
        this.ledger = ledger;
        this.warehouses = warehouses.stream()
            .sorted(Comparator.comparingInt(Warehouse::getPriority))
            .toList();
        this.suppliers = Map.copyOf(suppliers);
    }

    public ReservationResult reserve(List<OrderLine> lines, LocalDate today) {
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("Заказ не содержит позиций");
        }
        // все артикулы проверяются до изменения остатков
        List<Product> products = lines.stream().map(l -> catalog.get(l.article())).toList();

        List<Reservation> reservations = new ArrayList<>();
        List<Shortage> shortages = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            OrderLine line = lines.get(i);
            int need = line.quantity();
            for (Warehouse wh : warehouses) {
                if (need == 0) {
                    break;
                }
                Optional<StockItem> row = ledger.find(wh.getCode(), line.article());
                if (row.isEmpty()) {
                    continue;
                }
                int taken = row.get().reserve(need);
                if (taken > 0) {
                    need -= taken;
                    reservations.add(new Reservation(line.article(), wh.getCode(), taken,
                        wh.readyDate(today)));
                }
            }
            if (need > 0) {
                Supplier supplier = suppliers.get(products.get(i).getSupplierCode());
                shortages.add(new Shortage(line.article(), supplier.getCode(), need,
                    supplier.readyDate(today)));
            }
        }
        return new ReservationResult(reservations, shortages);
    }
}
