package ru.furniture.store.reservation;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import ru.furniture.store.model.StockItem;

/** Складской учет: индекс «склад + артикул -> строка остатка», поиск за O(1). */
public final class StockLedger {
    private final Map<Key, StockItem> rows = new HashMap<>();

    public StockLedger(Collection<StockItem> items) {
        for (StockItem item : items) {
            rows.put(new Key(item.getWarehouseCode(), item.getArticle()), item);
        }
    }

    public Optional<StockItem> find(String warehouseCode, String article) {
        return Optional.ofNullable(rows.get(new Key(warehouseCode, article)));
    }

    public int size() {
        return rows.size();
    }

    /** Составной ключ индекса остатков. */
    private record Key(String warehouseCode, String article) {
    }
}
