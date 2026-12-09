package ru.furniture.store.reservation;

import java.time.LocalDate;

/** Недостающее количество товара, включаемое в заявку поставщику. */
public record Shortage(String article, String supplierCode, int quantity, LocalDate readyDate) {
}
