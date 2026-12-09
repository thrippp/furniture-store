"""Проверка входных данных заказа до изменения остатков и расчетов."""


def check_lines(lines, products):
    """Проверяет позиции заказа: артикул есть в каталоге, количество > 0.

    products — индекс каталога «артикул -> товар». Проверка выполняется
    для всех позиций до начала обработки, поэтому при ошибке данные
    (например, резервы на складах) остаются неизменными.
    Сложность O(m), где m — число позиций.
    """
    if not lines:
        raise ValueError("Заказ не содержит позиций")
    for line in lines:
        article = line.get("article")
        if article not in products:
            raise ValueError(f"Неизвестный артикул: {article}")
        qty = line.get("qty")
        if not isinstance(qty, int) or isinstance(qty, bool) or qty <= 0:
            raise ValueError(
                f"Количество по артикулу {article} должно быть "
                f"целым положительным числом, получено: {qty}")
