package ru.furniture.store.model;

/** Фабрика-поставщик: товар, которого нет на складах, заказывается у нее. */
public final class Supplier extends AbstractSource {

    public Supplier(String code, String name, int leadDays) {
        super(code, name, leadDays);
    }
}
