package ru.furniture.store.model;

import java.time.LocalDate;

/**
 * Источник поступления товара для заказа: склад магазина, распределительный
 * центр или фабрика-поставщик. Позволяет единообразно вычислять дату готовности.
 */
public interface SupplySource {

    String getCode();

    String getName();

    /** Срок, через который товар из источника готов к отгрузке покупателю, дн. */
    int getLeadDays();

    default LocalDate readyDate(LocalDate today) {
        return today.plusDays(getLeadDays());
    }
}
