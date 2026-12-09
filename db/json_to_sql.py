"""Формирует db/data.sql: справочники из data/*.json и контрольный заказ.

Контрольный заказ рассчитывается модулями программы (резервирование,
стоимость, доставка), поэтому данные в БД совпадают с результатом main.py.
Запуск: python3 db/json_to_sql.py > db/data.sql
"""
import os
import sys
from datetime import date, timedelta

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "src"))

import delivery  # noqa: E402
import pricing  # noqa: E402
import reservation  # noqa: E402
import storage  # noqa: E402

TODAY = date(2026, 11, 3)
ORDER_NO = "20261103-001"
LINES = [{"article": "SF-101", "qty": 1}, {"article": "WD-301", "qty": 1},
         {"article": "CH-501", "qty": 4}]
DELIVERY = {"distance_km": 18, "floor": 7, "elevator": True,
            "assembly": True}
TARIFF_NAMES = {
    "extra_km_price": "Доставка: за километр сверх последней зоны",
    "free_delivery_from": "Порог бесплатной доставки",
    "lift_floor_item_price": "Подъем без лифта: за предмет и этаж",
    "lift_elevator_item_price": "Подъем на лифте: за предмет",
    "assembly_rate": "Сборка: доля от стоимости товаров",
    "assembly_min": "Сборка: минимальная стоимость",
}


def q(value):
    """Значение в синтаксисе SQL."""
    if value is None:
        return "NULL"
    if isinstance(value, bool):
        return "TRUE" if value else "FALSE"
    if isinstance(value, (int, float)):
        return str(value)
    return "'" + str(value).replace("'", "''") + "'"


def insert(table, columns, rows):
    """Оператор INSERT для нескольких строк."""
    values = ",\n  ".join(
        "(" + ", ".join(q(v) for v in row) + ")" for row in rows)
    return (f"INSERT INTO {table} ({', '.join(columns)}) VALUES\n  "
            f"{values};\n")


def main():
    d = storage.load_all()
    out = ["-- Сформировано db/json_to_sql.py из data/*.json.",
           "SET search_path TO furniture;", ""]

    categories = list(dict.fromkeys(p["category"] for p in d["catalog"]))
    cat_id = {name: i for i, name in enumerate(categories, start=1)}
    out.append(insert("category", ["category_id", "name"],
                      [(i, n) for n, i in cat_id.items()]))
    out.append(insert("supplier", ["supplier_code", "name", "lead_days"],
                      [(s["code"], s["name"], s["lead_days"])
                       for s in d["suppliers"]]))
    out.append(insert(
        "product",
        ["article", "category_id", "supplier_code", "name", "material",
         "color", "width_mm", "depth_mm", "height_mm", "price", "assembly"],
        [(p["article"], cat_id[p["category"]], p["supplier"], p["name"],
          p["material"], p["color"], p["width"], p["depth"], p["height"],
          p["price"], p["assembly"]) for p in d["catalog"]]))
    t = d["tariffs"]
    out.append(insert(
        "promotion", ["promotion_code", "category_id", "name", "percent",
                      "start_date", "end_date"],
        [(p["code"], cat_id[p["category"]], p["name"], p["percent"],
          p["start"], p["end"]) for p in t["promotions"]]))
    out.append(insert("promo_code", ["code", "percent"],
                      sorted(t["promo_codes"].items())))
    out.append(insert("service_tariff", ["tariff_code", "name", "value"],
                      [(k, n, t[k]) for k, n in TARIFF_NAMES.items()]))
    out.append(insert("warehouse", ["warehouse_code", "name", "priority",
                                    "lead_days"],
                      [(w["code"], w["name"], w["priority"], w["lead_days"])
                       for w in d["warehouses"]]))
    out.append(insert("delivery_zone", ["zone_code", "name", "max_km",
                                        "price"],
                      [(z["code"], z["name"], z["max_km"], z["price"])
                       for z in t["delivery_zones"]]))
    crews = d["crews"]
    out.append(insert("crew", ["crew_code", "name", "capacity"],
                      [(c["code"], c["name"], c["capacity"])
                       for c in crews["crews"]]))
    out.append(insert("crew_zone", ["crew_code", "zone_code"],
                      [(c["code"], z) for c in crews["crews"]
                       for z in c["zones"]]))
    out.append(insert("day_off", ["day", "reason"],
                      [(day, "Нерабочий праздничный день")
                       for day in crews["days_off"]]))

    # контрольный заказ: те же шаги, что в main.py
    res, short = reservation.reserve_items(
        LINES, d["stock"], d["warehouses"], d["suppliers"], d["catalog"],
        TODAY)
    cost = pricing.calc_order_cost(LINES, d["catalog"], t, DELIVERY, "TC10",
                                   TODAY)
    start = max(reservation.ready_date(res, short, TODAY),
                TODAY + timedelta(days=1))
    slot = delivery.plan_delivery(start, cost["zone"], crews,
                                  delivery.build_bookings(crews))

    # остатки — после резервирования контрольного заказа
    out.append(insert("stock_item", ["warehouse_code", "article", "quantity",
                                     "reserved"],
                      [(s["warehouse"], s["article"], s["qty"],
                        s["reserved"]) for s in d["stock"]]))
    out.append(insert("customer", ["customer_id", "full_name", "phone"],
                      [(1, "Иванова Мария Сергеевна",
                        "+7 (900) 000-00-00")]))
    out.append(insert("employee", ["employee_id", "full_name", "position"],
                      [(1, "Петров И. А.", "продавец-консультант")]))
    out.append(insert(
        "customer_order",
        ["order_no", "customer_id", "employee_id", "order_date", "status",
         "promo_code", "goods_total", "discount_total", "total"],
        [(ORDER_NO, 1, 1, TODAY.isoformat(), "оплачен", "TC10",
          cost["goods_total"], cost["discount_total"], cost["total"])]))
    out.append(insert("order_item", ["order_no", "article", "quantity",
                                     "sale_price", "percent"],
                      [(ORDER_NO, ln["article"], ln["qty"], ln["price"],
                        ln["percent"]) for ln in cost["lines"]]))
    out.append(insert("item_reservation",
                      ["order_no", "article", "warehouse_code", "quantity",
                       "ready_date"],
                      [(ORDER_NO, r["article"], r["warehouse"], r["qty"],
                        r["ready_date"].isoformat()) for r in res]))
    out.append(insert("payment", ["order_no", "paid_at", "amount", "method",
                                  "receipt_no"],
                      [(ORDER_NO, TODAY.isoformat() + " 15:20", cost["total"],
                        "карта", "0001")]))
    out.append(insert(
        "delivery",
        ["order_no", "zone_code", "crew_code", "address", "distance_km",
         "delivery_date", "floor", "elevator", "assembly", "delivery_cost",
         "lifting_cost", "assembly_cost"],
        [(ORDER_NO, cost["zone"], slot["crew"],
          "г. Москва, ул. Примерная, д. 1, кв. 70", DELIVERY["distance_km"],
          slot["date"].isoformat(), DELIVERY["floor"], DELIVERY["elevator"],
          DELIVERY["assembly"], cost["delivery_cost"], cost["lifting_cost"],
          cost["assembly_cost"])]))
    for i, (sup, items) in enumerate(
            reservation.supplier_requests(short).items(), start=1):
        ready = max(s["ready_date"] for s in short if s["supplier"] == sup)
        out.append(insert("supplier_request",
                          ["request_id", "supplier_code", "created_on",
                           "expected_on"],
                          [(i, sup, TODAY.isoformat(), ready.isoformat())]))
        out.append(insert("supplier_request_item",
                          ["request_id", "article", "order_no", "quantity"],
                          [(i, it["article"], ORDER_NO, it["qty"])
                           for it in items]))
    for seq, col in (("customer", "customer_id"), ("employee", "employee_id"),
                     ("supplier_request", "request_id"),
                     ("category", "category_id")):
        out.append(f"DO $$ BEGIN PERFORM setval(pg_get_serial_sequence("
                   f"'{seq}', '{col}'), (SELECT max({col}) FROM {seq})); "
                   f"END $$;")
    print("\n".join(out))


if __name__ == "__main__":
    main()
