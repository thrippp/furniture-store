package ru.furniture.store.reservation;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

/** Результат резервирования: резервы на складах и недостающие позиции. */
public record ReservationResult(List<Reservation> reservations, List<Shortage> shortages) {

    public ReservationResult {
        reservations = List.copyOf(reservations);
        shortages = List.copyOf(shortages);
    }

    /** Дата готовности всего заказа — наибольшая из дат готовности позиций. */
    public LocalDate readyDate(LocalDate today) {
        return Stream.concat(
                reservations.stream().map(Reservation::readyDate),
                shortages.stream().map(Shortage::readyDate))
            .max(LocalDate::compareTo)
            .orElse(today);
    }

    /** Заявки поставщикам: недостающие позиции, сгруппированные по поставщикам. */
    public Map<String, List<Shortage>> supplierRequests() {
        Map<String, List<Shortage>> requests = new TreeMap<>();
        for (Shortage s : shortages) {
            requests.computeIfAbsent(s.supplierCode(), k -> new ArrayList<>()).add(s);
        }
        return requests;
    }
}
