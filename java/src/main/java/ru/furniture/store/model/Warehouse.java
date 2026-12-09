package ru.furniture.store.model;

/** Склад магазина в ТЦ или распределительный центр; приоритет 0 — самый высокий. */
public final class Warehouse extends AbstractSource {
    private final int priority;

    public Warehouse(String code, String name, int priority, int leadDays) {
        super(code, name, leadDays);
        this.priority = priority;
    }

    public int getPriority() { return priority; }
}
