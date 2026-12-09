"""Тесты алгоритма 4: планирование доставки и сборки (операция A23)."""
import unittest
from datetime import date

from helpers import load_data
from delivery import build_bookings, plan_delivery


class DeliveryTest(unittest.TestCase):
    def setUp(self):
        self.crews = load_data()["crews"]
        self.bookings = build_bookings(self.crews)

    def plan(self, start, zone):
        return plan_delivery(start, zone, self.crews, self.bookings)

    def test_tc21_skip_day_off_and_full_days(self):
        """TC-21: 04.11 выходной, 05.11 занято, 06.11 свободна BR-2."""
        slot = self.plan(date(2026, 11, 4), "Z2")
        self.assertEqual(slot, {"date": date(2026, 11, 6), "crew": "BR-2"})
        self.assertEqual(self.bookings[("2026-11-06", "BR-2")], 2)

    def test_tc22_zone_served_by_one_crew(self):
        """TC-22: зону Z3 обслуживает только BR-2."""
        slot = self.plan(date(2026, 11, 8), "Z3")
        self.assertEqual(slot["crew"], "BR-2")

    def test_tc23_capacity_is_respected(self):
        """TC-23: шестой заказ на день уходит на следующий день."""
        day = date(2026, 11, 9)
        slots = [self.plan(day, "Z1") for _ in range(6)]
        self.assertEqual([s["date"] for s in slots].count(day), 5)
        self.assertEqual(slots[5]["date"], date(2026, 11, 10))

    def test_tc24_no_crew_for_zone(self):
        """TC-24: зону никто не обслуживает — слот не найден."""
        self.assertIsNone(self.plan(date(2026, 11, 9), "Z9"))


if __name__ == "__main__":
    unittest.main()
