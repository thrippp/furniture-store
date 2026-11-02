"""Форматирование результатов для вывода в консоль: таблицы и бланк заказа."""

WIDTH = 78


def money(value):
    """Сумма в рублях в формате «54 990,00»."""
    return f"{value:,.2f}".replace(",", " ").replace(".", ",")


def header(title):
    """Заголовок раздела вывода."""
    line = "=" * WIDTH
    return "\n" + line + "\n" + title.center(WIDTH) + "\n" + line


def format_selection(products):
    """Таблица подобранных товаров."""
    rows = [f"{'Артикул':<8} {'Наименование':<34} "
            f"{'Габариты, мм':<16} {'Цена, руб.':>12}"]
    for p in products:
        size = f"{p['width']}×{p['depth']}×{p['height']}"
        rows.append(f"{p['article']:<8} {p['name'][:34]:<34} "
                    f"{size:<16} {money(p['price']):>12}")
    if not products:
        rows.append("Подходящих товаров не найдено")
    return "\n".join(rows)


def format_reservations(reservations, shortages):
    """Результат резервирования и недостающие позиции."""
    rows = [f"{'Артикул':<8} {'Источник':<10} {'Кол-во':>6}  "
            f"{'Готовность':<10}"]
    for r in reservations:
        rows.append(f"{r['article']:<8} {r['warehouse']:<10} "
                    f"{r['qty']:>6}  {r['ready_date']:%d.%m.%Y}")
    for s in shortages:
        rows.append(f"{s['article']:<8} {s['supplier'] + '*':<10} "
                    f"{s['qty']:>6}  {s['ready_date']:%d.%m.%Y}")
    if shortages:
        rows.append("* нет на складах — позиция включается "
                    "в заявку поставщику")
    return "\n".join(rows)


def total_line(title, value):
    """Строка итогов бланка: название слева, сумма справа."""
    return f"{title:<56}{money(value):>22}"


def format_order_form(order):
    """Бланк заказа покупателя."""
    cost = order["cost"]
    customer = order["customer"]
    lines = [
        f"Заказ № {order['number']} от {order['date']:%d.%m.%Y}",
        f"Покупатель: {customer['name']}, тел. {customer['phone']}",
        f"Продавец-консультант: {order['seller']}",
        "-" * WIDTH,
        f"{'Наименование':<34} {'Кол.':>4} {'Цена':>11} "
        f"{'Скидка':>7} {'Сумма':>14}",
    ]
    for d in cost["lines"]:
        lines.append(f"{d['name'][:34]:<34} {d['qty']:>4} "
                     f"{money(d['price']):>11} "
                     f"{str(d['percent']) + '%':>7} {money(d['net']):>14}")
    lines += [
        "-" * WIDTH,
        total_line("Стоимость товаров без скидки", cost["goods_total"]),
        total_line("Скидка", cost["discount_total"]),
        total_line(f"Доставка (зона {cost['zone']})", cost["delivery_cost"]),
        total_line("Подъем на этаж", cost["lifting_cost"]),
        total_line("Сборка", cost["assembly_cost"]),
        total_line("ИТОГО К ОПЛАТЕ", cost["total"]),
        "-" * WIDTH,
    ]
    slot = order["delivery_slot"]
    if slot:
        lines.append(f"Доставка и сборка: {slot['date']:%d.%m.%Y}, "
                     f"{slot['crew']}, адрес: {order['address']}")
    else:
        lines.append("Свободный слот доставки в горизонте планирования "
                     "не найден")
    return "\n".join(lines)
