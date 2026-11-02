"""Алгоритм 4. Планирование доставки и сборки (операция A23)."""
from datetime import timedelta


def build_bookings(crews_data):
    """Индекс занятости бригад: (дата ISO, код бригады) -> число заказов, O(b)."""
    return {(b["date"], b["crew"]): b["count"] for b in crews_data["bookings"]}


def plan_delivery(start, zone_code, crews_data, bookings, horizon_days=30):
    """Ищет ближайший день не раньше start и бригаду, обслуживающую зону.

    Перебираются дни горизонта планирования и бригады в порядке кодов;
    выбирается первая бригада со свободной вместимостью. Найденный слот
    сразу бронируется в bookings. Возвращает {"date", "crew"} или None.
    Сложность O(H·c), где H — горизонт в днях, c — число бригад.
    """
    days_off = set(crews_data.get("days_off", []))
    crews = sorted(crews_data["crews"], key=lambda c: c["code"])
    for shift in range(horizon_days):
        day = start + timedelta(days=shift)
        iso = day.isoformat()
        if iso in days_off:
            continue
        for crew in crews:
            if zone_code not in crew["zones"]:
                continue
            booked = bookings.get((iso, crew["code"]), 0)
            if booked < crew["capacity"]:
                bookings[(iso, crew["code"])] = booked + 1
                return {"date": day, "crew": crew["code"]}
    return None
