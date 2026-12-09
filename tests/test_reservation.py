"""Тесты алгоритма 2: проверка наличия и резервирование (операция A21)."""
import unittest
from datetime import date

from helpers import load_data
from reservation import (free_qty, ready_date, reserve_items,
                         supplier_requests)

TODAY = date(2026, 11, 3)


class ReservationTest(unittest.TestCase):
    def setUp(self):
        self.d = load_data()

    def reserve(self, lines):
        d = self.d
        return reserve_items(lines, d["stock"], d["warehouses"],
                             d["suppliers"], d["catalog"], TODAY)

    def row(self, wh, article):
        return next(r for r in self.d["stock"]
                    if r["warehouse"] == wh and r["article"] == article)

    def test_tc06_store_first(self):
        """TC-06: товар есть на складе магазина — резерв там, готов сегодня."""
        res, short = self.reserve([{"article": "SF-101", "qty": 1}])
        self.assertEqual(short, [])
        self.assertEqual(res[0]["warehouse"], "WH-0")
        self.assertEqual(res[0]["ready_date"], TODAY)
        self.assertEqual(self.row("WH-0", "SF-101")["reserved"], 1)

    def test_tc07_split_and_shortage(self):
        """TC-07: 4 стула = 2 (магазин) + 1 (РЦ) + 1 в заявку поставщику."""
        res, short = self.reserve([{"article": "CH-501", "qty": 4}])
        self.assertEqual([(r["warehouse"], r["qty"]) for r in res],
                         [("WH-0", 2), ("WH-1", 1)])
        self.assertEqual(short[0]["qty"], 1)
        self.assertEqual(short[0]["supplier"], "SUP-4")
        self.assertEqual(ready_date(res, short, TODAY), date(2026, 11, 8))
        self.assertEqual(supplier_requests(short),
                         {"SUP-4": [{"article": "CH-501", "qty": 1}]})

    def test_tc08_reserved_not_free(self):
        """TC-08: уже зарезервированный остаток не выдается повторно."""
        self.assertEqual(free_qty(self.row("WH-0", "SF-103")), 0)
        res, short = self.reserve([{"article": "SF-103", "qty": 1}])
        self.assertEqual(res, [])
        self.assertEqual(short[0]["qty"], 1)

    def test_tc09_zero_or_negative_qty_rejected(self):
        """TC-09: количество 0 или меньше — ошибка ввода."""
        for qty in (0, -2):
            with self.assertRaises(ValueError):
                self.reserve([{"article": "SF-101", "qty": qty}])

    def test_tc10_unknown_article_no_side_effects(self):
        """TC-10: неизвестный артикул — ошибка, остатки не изменяются."""
        with self.assertRaises(ValueError):
            self.reserve([{"article": "SF-101", "qty": 1},
                          {"article": "XX-000", "qty": 1}])
        self.assertEqual(self.row("WH-0", "SF-101")["reserved"], 0)

    def test_tc29_empty_order_rejected(self):
        """TC-29: заказ без позиций — ошибка ввода."""
        with self.assertRaises(ValueError):
            self.reserve([])


if __name__ == "__main__":
    unittest.main()
