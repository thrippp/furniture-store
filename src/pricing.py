"""Алгоритм 3. Расчет стоимости заказа (операция A22)."""
import math
from datetime import date

from storage import index_by


def is_active(promo, day):
    """Действует ли акция в указанный день (границы включительно)."""
    start = date.fromisoformat(promo["start"])
    end = date.fromisoformat(promo["end"])
    return start <= day <= end


def discount_percent(product, promotions, promo_percent, day):
    """Скидка на товар, %: наибольшая из скидки по промокоду и акций.

    Скидки не суммируются — покупателю предоставляется одна, самая выгодная.
    """
    best = promo_percent
    for promo in promotions:
        if promo["category"] == product["category"] and is_active(promo, day):
            best = max(best, promo["percent"])
    return best


def find_zone(distance_km, zones):
    """Определяет зону доставки по расстоянию от ТЦ.

    Возвращает (зона, км сверх последней зоны). Зоны просматриваются
    по возрастанию границы, O(z).
    """
    ordered = sorted(zones, key=lambda z: z["max_km"])
    for zone in ordered:
        if distance_km <= zone["max_km"]:
            return zone, 0
    last = ordered[-1]
    return last, math.ceil(distance_km - last["max_km"])


def calc_order_cost(lines, catalog, tariffs, delivery, promo_code, day):
    """Рассчитывает стоимость заказа.

    lines    — позиции {"article", "qty"};
    delivery — None (самовывоз) или словарь с ключами
               "distance_km", "floor", "elevator", "assembly";
    promo_code — промокод или None; day — дата оформления.
    Сложность O(m·a + z), где m — позиций, a — акций, z — зон доставки.
    """
    products = index_by(catalog, "article")
    promo_percent = 0
    if promo_code:
        promo_percent = tariffs["promo_codes"].get(promo_code, 0)

    details = []
    goods_total = discount_total = assembly_base = 0.0
    items_count = 0
    for line in lines:
        product = products[line["article"]]
        percent = discount_percent(product, tariffs["promotions"],
                                   promo_percent, day)
        amount = product["price"] * line["qty"]
        discount = round(amount * percent / 100, 2)
        net = amount - discount
        details.append({
            "article": product["article"], "name": product["name"],
            "qty": line["qty"], "price": product["price"],
            "percent": percent, "discount": discount, "net": net,
        })
        goods_total += amount
        discount_total += discount
        items_count += line["qty"]
        if product["assembly"]:
            assembly_base += net

    net_total = goods_total - discount_total
    delivery_cost = lifting_cost = assembly_cost = 0.0
    zone = None
    if delivery is not None:
        zone, extra_km = find_zone(delivery["distance_km"],
                                   tariffs["delivery_zones"])
        if net_total < tariffs["free_delivery_from"]:
            delivery_cost = (zone["price"]
                             + extra_km * tariffs["extra_km_price"])
        if delivery["floor"] > 1:
            if delivery["elevator"]:
                lifting_cost = (tariffs["lift_elevator_item_price"]
                                * items_count)
            else:
                lifting_cost = (tariffs["lift_floor_item_price"]
                                * (delivery["floor"] - 1) * items_count)
        if delivery.get("assembly") and assembly_base > 0:
            assembly_cost = max(
                tariffs["assembly_min"],
                round(assembly_base * tariffs["assembly_rate"], 2))

    return {
        "lines": details,
        "goods_total": round(goods_total, 2),
        "discount_total": round(discount_total, 2),
        "net_total": round(net_total, 2),
        "zone": zone["code"] if zone else None,
        "delivery_cost": round(delivery_cost, 2),
        "lifting_cost": round(lifting_cost, 2),
        "assembly_cost": round(assembly_cost, 2),
        "total": round(net_total + delivery_cost + lifting_cost
                       + assembly_cost, 2),
    }
