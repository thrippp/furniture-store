"""Тесты алгоритма 1: подбор мебели по параметрам (операция A1)."""
import unittest

from helpers import load_data
from selection import matches, select_furniture


class SelectionTest(unittest.TestCase):
    def setUp(self):
        self.catalog = load_data()["catalog"]

    def test_tc01_demo_criteria(self):
        """TC-01: серый диван до 2300 мм и 60 000 руб. — два товара."""
        found = select_furniture(self.catalog, {
            "category": "Диваны", "max_width": 2300,
            "budget": 60000, "colors": ["серый"]})
        self.assertEqual([p["article"] for p in found], ["SF-103", "SF-101"])

    def test_tc02_sorted_by_price(self):
        """TC-02: результат упорядочен по возрастанию цены."""
        found = select_furniture(self.catalog, {})
        prices = [p["price"] for p in found]
        self.assertEqual(prices, sorted(prices))
        self.assertEqual(len(found), len(self.catalog))

    def test_tc03_boundary_inclusive(self):
        """TC-03: товар с габаритом и ценой ровно на границе подходит."""
        p = self.catalog[0]
        crit = {"max_width": p["width"], "max_depth": p["depth"],
                "max_height": p["height"], "budget": p["price"]}
        self.assertTrue(matches(p, crit))
        crit["max_width"] = p["width"] - 1
        self.assertFalse(matches(p, crit))

    def test_tc04_nothing_found(self):
        """TC-04: бюджет меньше любой цены — пустой результат."""
        self.assertEqual(select_furniture(self.catalog, {"budget": 1}), [])

    def test_tc05_material_and_color_lists(self):
        """TC-05: фильтр по списку материалов и цветов."""
        found = select_furniture(self.catalog,
                                 {"materials": ["массив березы"]})
        self.assertTrue(found)
        self.assertTrue(all(p["material"] == "массив березы" for p in found))


if __name__ == "__main__":
    unittest.main()
