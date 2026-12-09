"""Тесты алгоритма 3: расчет стоимости заказа (операция A22)."""
import unittest
from datetime import date

from helpers import load_data
from pricing import calc_order_cost, discount_percent, find_zone

TODAY = date(2026, 11, 3)
DEMO_LINES = [{"article": "SF-101", "qty": 1},
              {"article": "WD-301", "qty": 1},
              {"article": "CH-501", "qty": 4}]
DEMO_DELIVERY = {"distance_km": 18, "floor": 7,
                 "elevator": True, "assembly": True}


class PricingTest(unittest.TestCase):
    def setUp(self):
        self.d = load_data()

    def cost(self, lines, delivery=None, promo=None, day=TODAY):
        return calc_order_cost(lines, self.d["catalog"], self.d["tariffs"],
                               delivery, promo, day)

    def test_tc11_demo_order(self):
        """TC-11: контрольный пример — итог 121 699,75 руб."""
        c = self.cost(DEMO_LINES, DEMO_DELIVERY, "TC10")
        self.assertEqual(c["net_total"], 107896.50)
        self.assertEqual(c["delivery_cost"], 1990)
        self.assertEqual(c["lifting_cost"], 3000)
        self.assertEqual(c["assembly_cost"], 8813.25)
        self.assertEqual(c["total"], 121699.75)

    def test_tc12_best_discount_not_summed(self):
        """TC-12: из акции 15 % и промокода 10 % берется большая скидка."""
        sofa = next(p for p in self.d["catalog"] if p["article"] == "SF-101")
        self.assertEqual(discount_percent(
            sofa, self.d["tariffs"]["promotions"], 10, TODAY), 15)
        self.assertEqual(discount_percent(
            sofa, self.d["tariffs"]["promotions"], 10, date(2026, 12, 1)),
            10)

    def test_tc13_promotion_period_inclusive(self):
        """TC-13: акция действует в первый и последний день периода."""
        sofa = next(p for p in self.d["catalog"] if p["article"] == "SF-101")
        promos = self.d["tariffs"]["promotions"]
        for day in (date(2026, 10, 1), date(2026, 11, 30)):
            self.assertEqual(discount_percent(sofa, promos, 0, day), 15)
        self.assertEqual(discount_percent(sofa, promos, 0,
                                          date(2026, 9, 30)), 0)

    def test_tc14_zone_boundaries(self):
        """TC-14: 10 км — зона Z1, 10,5 км — Z2, 53,2 км — Z3 + 4 км."""
        zones = self.d["tariffs"]["delivery_zones"]
        self.assertEqual(find_zone(10, zones)[0]["code"], "Z1")
        self.assertEqual(find_zone(10.5, zones)[0]["code"], "Z2")
        zone, extra = find_zone(53.2, zones)
        self.assertEqual((zone["code"], extra), ("Z3", 4))

    def test_tc15_free_delivery_threshold(self):
        """TC-15: от 150 000 руб. со скидкой доставка бесплатна."""
        c = self.cost([{"article": "SF-102", "qty": 3}],
                      {"distance_km": 5, "floor": 1, "elevator": False,
                       "assembly": False})
        self.assertGreaterEqual(c["net_total"], 150000)
        self.assertEqual(c["delivery_cost"], 0)

    def test_tc16_lifting_without_elevator(self):
        """TC-16: без лифта: 250 руб. x (этаж - 1) x число предметов."""
        c = self.cost([{"article": "CH-501", "qty": 2}],
                      {"distance_km": 5, "floor": 5, "elevator": False,
                       "assembly": False})
        self.assertEqual(c["lifting_cost"], 250 * 4 * 2)

    def test_tc17_assembly_minimum(self):
        """TC-17: сборка дешевле минимума — берется минимум 1 500 руб."""
        c = self.cost([{"article": "TB-402", "qty": 1}],
                      {"distance_km": 5, "floor": 1, "elevator": False,
                       "assembly": True})
        self.assertEqual(c["assembly_cost"], 1500)

    def test_tc18_half_kopeck_rounds_up(self):
        """TC-18: сборка 10 % от 15 206,65 = 1 520,665 -> 1 520,67 руб."""
        self.d["catalog"].append({
            "article": "TS-999", "name": "Тестовый шкаф", "category": "Шкафы",
            "supplier": "SUP-3", "material": "ЛДСП", "color": "белый",
            "width": 1000, "depth": 500, "height": 2000, "price": 16007,
            "assembly": True})
        c = self.cost([{"article": "TS-999", "qty": 1}],
                      {"distance_km": 5, "floor": 1, "elevator": False,
                       "assembly": True}, promo="WELCOME5")
        self.assertEqual(c["net_total"], 15206.65)
        self.assertEqual(c["assembly_cost"], 1520.67)

    def test_tc19_invalid_qty_rejected(self):
        """TC-19: отрицательное количество не должно давать скидку к итогу."""
        with self.assertRaises(ValueError):
            self.cost([{"article": "SF-101", "qty": 1},
                       {"article": "CH-501", "qty": -3}])

    def test_tc20_promo_code_case_and_unknown(self):
        """TC-20: промокод без учета регистра; неизвестный — ошибка."""
        lines = [{"article": "TB-402", "qty": 1}]
        self.assertEqual(self.cost(lines, promo=" tc10 ")["discount_total"],
                         999)
        with self.assertRaises(ValueError):
            self.cost(lines, promo="TC100")

    def test_tc30_negative_distance_rejected(self):
        """TC-30: отрицательное расстояние доставки — ошибка ввода."""
        with self.assertRaises(ValueError):
            self.cost([{"article": "TB-402", "qty": 1}],
                      {"distance_km": -1, "floor": 1, "elevator": False,
                       "assembly": False})


if __name__ == "__main__":
    unittest.main()
