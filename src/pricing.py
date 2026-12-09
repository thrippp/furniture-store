"""Алгоритм 3. Расчет стоимости заказа (операция A22).

Денежные суммы считаются в типе Decimal и округляются до копеек
по правилам арифметики (половина копейки — вверх). Тип float для денег
не используется: двоичное представление дробей дает ошибки округления.
"""
import math
from datetime import date
from decimal import ROUND_HALF_UP, Decimal

from storage import index_by
from validation import check_lines

KOPECK = Decimal("0.01")


def rub(value):
    """Переводит число в Decimal и округляет до копеек (половина — вверх)."""
    return Decimal(str(value)).quantize(KOPECK, rounding=ROUND_HALF_UP)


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


def promo_code_percent(promo_code, promo_codes):
    """Скидка по промокоду, %. Регистр и пробелы по краям не учитываются.

    Пустой промокод — скидки нет; неизвестный — ошибка ValueError, чтобы
    продавец не оформил заказ без обещанной покупателю скидки.
    """
    if not promo_code or not promo_code.strip():
        return 0
    code = promo_code.strip().upper()
    known = {key.upper(): value for key, value in promo_codes.items()}
    if code not in known:
        raise ValueError(f"Неизвестный промокод: {promo_code.strip()}")
    return known[code]


def find_zone(distance_km, zones):
    """Определяет зону доставки по расстоянию от ТЦ.

    Возвращает (зона, км сверх последней зоны). Зоны просматриваются
    по возрастанию границы, O(z).
    """
    if distance_km < 0:
        raise ValueError("Расстояние доставки не может быть отрицательным")
    ordered = sorted(zones, key=lambda z: z["max_km"])
    for zone in ordered:
        if distance_km <= zone["max_km"]:
            return zone, 0
    last = ordered[-1]
    return last, math.ceil(distance_km - last["max_km"])


def lifting_price(delivery, tariffs, items_count):
    """Стоимость подъема на этаж: с лифтом — за предмет, без — за этаж."""
    if delivery["floor"] <= 1:
        return Decimal(0)
    if delivery["elevator"]:
        return rub(tariffs["lift_elevator_item_price"]) * items_count
    return (rub(tariffs["lift_floor_item_price"])
            * (delivery["floor"] - 1) * items_count)


def calc_order_cost(lines, catalog, tariffs, delivery, promo_code, day):
    """Рассчитывает стоимость заказа.

    lines    — позиции {"article", "qty"};
    delivery — None (самовывоз) или словарь с ключами
               "distance_km", "floor", "elevator", "assembly";
    promo_code — промокод или None; day — дата оформления.
    Суммы в результате — числа float, уже округленные до копеек.
    Сложность O(m·a + z), где m — позиций, a — акций, z — зон доставки.
    """
    products = index_by(catalog, "article")
    check_lines(lines, products)
    promo_percent = promo_code_percent(promo_code, tariffs["promo_codes"])

    details = []
    goods_total = discount_total = assembly_base = Decimal(0)
    items_count = 0
    for line in lines:
        product = products[line["article"]]
        percent = discount_percent(product, tariffs["promotions"],
                                   promo_percent, day)
        amount = rub(product["price"]) * line["qty"]
        discount = rub(amount * percent / 100)
        net = amount - discount
        details.append({
            "article": product["article"], "name": product["name"],
            "qty": line["qty"], "price": product["price"],
            "percent": percent, "discount": float(discount),
            "net": float(net),
        })
        goods_total += amount
        discount_total += discount
        items_count += line["qty"]
        if product["assembly"]:
            assembly_base += net

    net_total = goods_total - discount_total
    delivery_cost = lifting_cost = assembly_cost = Decimal(0)
    zone = None
    if delivery is not None:
        zone, extra_km = find_zone(delivery["distance_km"],
                                   tariffs["delivery_zones"])
        if net_total < rub(tariffs["free_delivery_from"]):
            delivery_cost = (rub(zone["price"])
                             + extra_km * rub(tariffs["extra_km_price"]))
        lifting_cost = lifting_price(delivery, tariffs, items_count)
        if delivery.get("assembly") and assembly_base > 0:
            assembly_cost = max(
                rub(tariffs["assembly_min"]),
                rub(assembly_base * Decimal(str(tariffs["assembly_rate"]))))

    total = net_total + delivery_cost + lifting_cost + assembly_cost
    return {
        "lines": details,
        "goods_total": float(goods_total),
        "discount_total": float(discount_total),
        "net_total": float(net_total),
        "zone": zone["code"] if zone else None,
        "delivery_cost": float(delivery_cost),
        "lifting_cost": float(lifting_cost),
        "assembly_cost": float(assembly_cost),
        "total": float(total),
    }
