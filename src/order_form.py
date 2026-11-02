"""Форматирование результатов для вывода в консоль (бланк заказа и таблицы)."""

WIDTH = 78


def money(value):
    """Сумма в рублях в формате «54 990,00»."""
    text = f"{value:,.2f}".replace(",", " ").replace(".", ",")
    return text


def header(title):
    """Заголовок раздела вывода."""
    return "\n" + "=" * WIDTH + "\n" + title.center(WIDTH) + "\n" + "=" * WIDTH


def format_selection(products):
    """Таблица подобранных товаров."""
    rows = [f"{'Артикул':<8} {'Наименование':<34} {'Габариты, мм':<16} {'Цена, руб.':>12}"]
    for p in products:
        size = f"{p['width']}×{p['depth']}×{p['height']}"
        rows.append(f"{p['article']:<8} {p['name'][:34]:<34} {size:<16} {money(p['price']):>12}")
    if not products:
        rows.append("Подходящих товаров не найдено")
    return "\n".join(rows)


def format_reservations(reservations, shortages):
    """Результат резервирования и недостающие позиции."""
    rows = [f"{'Артикул':<8} {'Источник':<10} {'Кол-во':>6}  {'Готовность':<10}"]
    for r in reservations:
        rows.append(f"{r['article']:<8} {r['warehouse']:<10} {r['qty']:>6}  {r['ready_date']:%d.%m.%Y}")
    for s in shortages:
        rows.append(f"{s['article']:<8} {s['supplier'] + '*':<10} {s['qty']:>6}  {s['ready_date']:%d.%m.%Y}")
    if shortages:
        rows.append("* нет на складах — позиция включается в заявку поставщику")
    return "\n".join(rows)


def format_order_form(order):
    """Бланк заказа покупателя."""
    cost = order["cost"]
    lines = [
        f"Заказ № {order['number']} от {order['date']:%d.%m.%Y}",
        f"Покупатель: {order['customer']['name']}, тел. {order['customer']['phone']}",
        f"Продавец-консультант: {order['seller']}",
        "-" * WIDTH,
        f"{'Наименование':<34} {'Кол.':>4} {'Цена':>11} {'Скидка':>7} {'Сумма':>14}",
    ]
    for d in cost["lines"]:
        lines.append(f"{d['name'][:34]:<34} {d['qty']:>4} {money(d['price']):>11} "
                     f"{str(d['percent']) + '%':>7} {money(d['net']):>14}")
    lines += [
        "-" * WIDTH,
        f"{'Стоимость товаров без скидки':<56}{money(cost['goods_total']):>22}",
        f"{'Скидка':<56}{money(cost['discount_total']):>22}",
        f"{'Доставка (зона ' + str(cost['zone']) + ')':<56}{money(cost['delivery_cost']):>22}",
        f"{'Подъем на этаж':<56}{money(cost['lifting_cost']):>22}",
        f"{'Сборка':<56}{money(cost['assembly_cost']):>22}",
        f"{'ИТОГО К ОПЛАТЕ':<56}{money(cost['total']):>22}",
        "-" * WIDTH,
    ]
    slot = order["delivery_slot"]
    if slot:
        lines.append(f"Доставка и сборка: {slot['date']:%d.%m.%Y}, {slot['crew']}, "
                     f"адрес: {order['address']}")
    else:
        lines.append("Свободный слот доставки в горизонте планирования не найден")
    return "\n".join(lines)
