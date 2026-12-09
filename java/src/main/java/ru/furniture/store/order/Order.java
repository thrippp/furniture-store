package ru.furniture.store.order;

import java.time.LocalDate;
import java.util.Optional;

import ru.furniture.store.delivery.DeliverySlot;
import ru.furniture.store.model.Customer;
import ru.furniture.store.pricing.OrderCost;

/** Заказ покупателя: реквизиты, стоимость и назначенный слот доставки. */
public record Order(String number, LocalDate date, Customer customer, String seller,
                    String address, OrderCost cost, Optional<DeliverySlot> slot) {
}
