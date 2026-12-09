package ru.furniture.store.model;

import java.util.Objects;

/** Общая часть источников товара: код, наименование и срок готовности. */
public abstract class AbstractSource implements SupplySource {
    private final String code;
    private final String name;
    private final int leadDays;

    protected AbstractSource(String code, String name, int leadDays) {
        this.code = Objects.requireNonNull(code, "code");
        this.name = Objects.requireNonNull(name, "name");
        if (leadDays < 0) {
            throw new IllegalArgumentException("Срок не может быть отрицательным: " + code);
        }
        this.leadDays = leadDays;
    }

    @Override
    public String getCode() { return code; }

    @Override
    public String getName() { return name; }

    @Override
    public int getLeadDays() { return leadDays; }

    @Override
    public String toString() {
        return code + " " + name;
    }
}
