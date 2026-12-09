package ru.furniture.store.model;

/** Строка складского учета: остаток товара на складе и его резерв. */
public final class StockItem {
    private final String warehouseCode;
    private final String article;
    private int quantity;
    private int reserved;

    public StockItem(String warehouseCode, String article, int quantity, int reserved) {
        if (quantity < 0 || reserved < 0 || reserved > quantity) {
            throw new IllegalArgumentException(
                "Некорректный остаток " + article + " на складе " + warehouseCode);
        }
        this.warehouseCode = warehouseCode;
        this.article = article;
        this.quantity = quantity;
        this.reserved = reserved;
    }

    public String getWarehouseCode() { return warehouseCode; }
    public String getArticle() { return article; }
    public int getQuantity() { return quantity; }
    public int getReserved() { return reserved; }

    /** Свободный (незарезервированный) остаток. */
    public int free() {
        return quantity - reserved;
    }

    /** Резервирует не больше свободного остатка; возвращает зарезервированное количество. */
    public int reserve(int need) {
        int take = Math.min(need, free());
        if (take > 0) {
            reserved += take;
        }
        return Math.max(take, 0);
    }

    /** Снимает резерв (отмена заказа). */
    public void release(int qty) {
        reserved = Math.max(0, reserved - qty);
    }
}
