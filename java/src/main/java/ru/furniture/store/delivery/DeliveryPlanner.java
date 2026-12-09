package ru.furniture.store.delivery;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Алгоритм 4. Планирование доставки и сборки (операция A23).
 * Перебираются дни горизонта планирования, начиная с даты готовности, и бригады
 * в порядке кодов; выбирается первая бригада, обслуживающая зону, со свободной
 * вместимостью. Сложность O(H·c), где H — горизонт, c — число бригад.
 */
public final class DeliveryPlanner {
    private final List<Crew> crews;
    private final Set<LocalDate> daysOff;
    private final Map<LocalDate, Map<String, Integer>> bookings = new HashMap<>();
    private final int horizonDays;

    public DeliveryPlanner(List<Crew> crews, Set<LocalDate> daysOff, int horizonDays) {
        this.crews = crews.stream().sorted(Comparator.comparing(Crew::code)).toList();
        this.daysOff = Set.copyOf(daysOff);
        this.horizonDays = horizonDays;
    }

    /** Учитывает уже принятые заказы бригады на дату. */
    public void addBooking(LocalDate date, String crewCode, int count) {
        bookings.computeIfAbsent(date, d -> new HashMap<>()).merge(crewCode, count, Integer::sum);
    }

    public int booked(LocalDate date, String crewCode) {
        return bookings.getOrDefault(date, Map.of()).getOrDefault(crewCode, 0);
    }

    /** Ближайший свободный слот не раньше start; найденный слот сразу бронируется. */
    public Optional<DeliverySlot> plan(LocalDate start, String zoneCode) {
        for (int shift = 0; shift < horizonDays; shift++) {
            LocalDate day = start.plusDays(shift);
            if (daysOff.contains(day)) {
                continue;
            }
            for (Crew crew : crews) {
                if (crew.serves(zoneCode) && booked(day, crew.code()) < crew.capacity()) {
                    addBooking(day, crew.code(), 1);
                    return Optional.of(new DeliverySlot(day, crew.code()));
                }
            }
        }
        return Optional.empty();
    }
}
