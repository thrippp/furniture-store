package ru.furniture.store.model;

/** Параметры доставки: расстояние от ТЦ, этаж, наличие лифта, необходимость сборки. */
public record DeliveryRequest(double distanceKm, int floor, boolean elevator, boolean assembly) {

    public DeliveryRequest {
        if (distanceKm < 0) {
            throw new IllegalArgumentException("Расстояние доставки не может быть отрицательным");
        }
    }
}
