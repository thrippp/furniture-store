"""Алгоритм 2. Проверка наличия и резервирование мебели на складах (операция A21)."""
from datetime import timedelta

from storage import index_by


def free_qty(row):
    """Свободный (незарезервированный) остаток строки складского учета."""
    return row["qty"] - row["reserved"]


def build_stock_index(stock):
    """Индекс остатков: (склад, артикул) -> строка остатка. Строится за O(s)."""
    return {(row["warehouse"], row["article"]): row for row in stock}


def reserve_items(lines, stock, warehouses, suppliers, catalog, today):
    """Резервирует позиции заказа на складах по порядку приоритета складов.

    lines — список позиций {"article": ..., "qty": ...}.
    Возвращает (reservations, shortages):
      reservations — что и где зарезервировано, с датой готовности к отгрузке;
      shortages    — недостающее количество для заявки поставщику.
    Остатки в stock изменяются (увеличивается поле reserved).
    Сложность O(s + m·w), где s — строк остатков, m — позиций, w — складов.
    """
    stock_index = build_stock_index(stock)
    products = index_by(catalog, "article")
    supplier_index = index_by(suppliers, "code")
    ordered_wh = sorted(warehouses, key=lambda w: w["priority"])

    reservations, shortages = [], []
    for line in lines:
        need = line["qty"]
        for wh in ordered_wh:
            if need == 0:
                break
            row = stock_index.get((wh["code"], line["article"]))
            if row is None:
                continue
            take = min(need, free_qty(row))
            if take > 0:
                row["reserved"] += take
                need -= take
                reservations.append({
                    "article": line["article"],
                    "warehouse": wh["code"],
                    "qty": take,
                    "ready_date": today + timedelta(days=wh["lead_days"]),
                })
        if need > 0:
            supplier = supplier_index[products[line["article"]]["supplier"]]
            shortages.append({
                "article": line["article"],
                "supplier": supplier["code"],
                "qty": need,
                "ready_date": today + timedelta(days=supplier["lead_days"]),
            })
    return reservations, shortages


def ready_date(reservations, shortages, today):
    """Дата, когда весь заказ будет на складе: максимум дат готовности позиций."""
    dates = [r["ready_date"] for r in reservations] + [s["ready_date"] for s in shortages]
    return max(dates) if dates else today


def supplier_requests(shortages):
    """Группирует недостающие позиции по поставщикам (заявки поставщикам)."""
    requests = {}
    for item in shortages:
        requests.setdefault(item["supplier"], []).append(
            {"article": item["article"], "qty": item["qty"]})
    return requests
