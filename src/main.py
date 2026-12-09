"""Демонстрация процедурной реализации: обслуживание покупателя в ТЦ.

Запуск: python3 src/main.py
"""
import os
from datetime import date, timedelta

import delivery
import order_form
import pricing
import reservation
import selection
import storage

# Фиксированная дата делает пример воспроизводимым.
TODAY = date(2026, 11, 3)
OUT_DIR = os.path.join(
    os.path.dirname(os.path.abspath(__file__)), "..", "orders")


def demo():
    """Сценарий: подбор, резервирование, расчет, доставка, бланк."""
    data = storage.load_all()

    # A1. Серый диван шириной до 2,3 м и не дороже 60 000 руб.
    criteria = {"category": "Диваны", "max_width": 2300,
                "budget": 60000, "colors": ["серый"]}
    found = selection.select_furniture(data["catalog"], criteria)
    print(order_form.header("A1. Подбор мебели по параметрам покупателя"))
    print("Критерии:", criteria)
    print(order_form.format_selection(found))

    # Покупатель выбрал диван, шкаф-купе и четыре стула.
    lines = [{"article": "SF-101", "qty": 1},
             {"article": "WD-301", "qty": 1},
             {"article": "CH-501", "qty": 4}]

    # A21. Проверка наличия и резервирование.
    reserved, shortages = reservation.reserve_items(
        lines, data["stock"], data["warehouses"], data["suppliers"],
        data["catalog"], TODAY)
    print(order_form.header("A21. Проверка наличия и резервирование"))
    print(order_form.format_reservations(reserved, shortages))
    print("Заявки поставщикам:", reservation.supplier_requests(shortages))

    # A22. Расчет стоимости: 18 км, 7 этаж с лифтом, сборка, промокод.
    delivery_params = {"distance_km": 18, "floor": 7,
                       "elevator": True, "assembly": True}
    cost = pricing.calc_order_cost(lines, data["catalog"], data["tariffs"],
                                   delivery_params, "TC10", TODAY)

    # A23. Дата доставки: не раньше готовности заказа и следующего дня.
    start = max(reservation.ready_date(reserved, shortages, TODAY),
                TODAY + timedelta(days=1))
    bookings = delivery.build_bookings(data["crews"])
    slot = delivery.plan_delivery(start, cost["zone"], data["crews"],
                                  bookings)

    order = {
        "number": TODAY.strftime("%Y%m%d") + "-001", "date": TODAY,
        "customer": {"name": "Иванова Мария Сергеевна",
                     "phone": "+7 (900) 000-00-00"},
        "seller": "Петров И. А.",
        "address": "г. Москва, ул. Примерная, д. 1, кв. 70",
        "cost": cost, "delivery_slot": slot,
    }
    print(order_form.header("A23. Бланк заказа покупателя"))
    print(order_form.format_order_form(order))

    # Даты переводятся в строки ISO, чтобы сохранить заказ в JSON.
    record = dict(order, date=TODAY.isoformat())
    if slot:
        record["delivery_slot"] = {"date": slot["date"].isoformat(),
                                   "crew": slot["crew"]}
    path = os.path.join(OUT_DIR, f"order_{order['number']}.json")
    storage.save_json(record, path)
    print(f"\nЗаказ сохранен: orders/{os.path.basename(path)}")


if __name__ == "__main__":
    demo()
