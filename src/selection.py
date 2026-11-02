"""Алгоритм 1. Подбор мебели по параметрам, заданным покупателем (операция A1)."""


def matches(product, criteria):
    """Проверяет, удовлетворяет ли товар всем заданным критериям.

    criteria — словарь, любой ключ может отсутствовать:
      category  — категория товара;
      max_width, max_depth, max_height — предельные габариты, мм;
      budget    — максимальная цена, руб.;
      colors    — допустимые цвета (список);
      materials — допустимые материалы (список).
    """
    if "category" in criteria and product["category"] != criteria["category"]:
        return False
    for size in ("width", "depth", "height"):
        limit = criteria.get("max_" + size)
        if limit is not None and product[size] > limit:
            return False
    budget = criteria.get("budget")
    if budget is not None and product["price"] > budget:
        return False
    colors = criteria.get("colors")
    if colors and product["color"] not in colors:
        return False
    materials = criteria.get("materials")
    if materials and product["material"] not in materials:
        return False
    return True


def select_furniture(catalog, criteria, sort_by="price", descending=False):
    """Возвращает товары, подходящие под критерии, отсортированные по полю sort_by.

    Фильтрация — один проход по каталогу, O(n);
    сортировка найденных k товаров — O(k log k).
    """
    found = []
    for product in catalog:
        if matches(product, criteria):
            found.append(product)
    found.sort(key=lambda p: p[sort_by], reverse=descending)
    return found
