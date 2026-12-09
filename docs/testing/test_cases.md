# Тестовые сценарии

Сценарии общие для процедурной (Python, `tests/`) и объектно-ориентированной (Java, `java/src/test`) реализаций. Пустая ячейка — сценарий не применим к реализации.

| ID | Сценарий | Python | Java |
|---|---|---|---|
| TC-01 | серый диван до 2300 мм и 60 000 руб. — два товара. | test_selection.py | SelectionServiceTest.java |
| TC-02 | результат упорядочен по возрастанию цены. | test_selection.py | SelectionServiceTest.java |
| TC-03 | товар с габаритом и ценой ровно на границе подходит. | test_selection.py | SelectionServiceTest.java |
| TC-04 | бюджет меньше любой цены — пустой результат. | test_selection.py | SelectionServiceTest.java |
| TC-05 | фильтр по списку материалов и цветов. | test_selection.py | SelectionServiceTest.java |
| TC-06 | товар есть на складе магазина — резерв там, готов сегодня. | test_reservation.py | ReservationServiceTest.java |
| TC-07 | 4 стула = 2 (магазин) + 1 (РЦ) + 1 в заявку поставщику. | test_reservation.py | ReservationServiceTest.java |
| TC-08 | уже зарезервированный остаток не выдается повторно. | test_reservation.py | ReservationServiceTest.java |
| TC-09 | количество 0 или меньше — ошибка ввода. | test_reservation.py | ReservationServiceTest.java |
| TC-10 | неизвестный артикул — ошибка, остатки не изменяются. | test_reservation.py | ReservationServiceTest.java |
| TC-11 | контрольный пример — итог 121 699,75 руб. | test_pricing.py | PricingServiceTest.java |
| TC-12 | из акции 15 % и промокода 10 % берется большая скидка. | test_pricing.py | PricingServiceTest.java |
| TC-13 | акция действует в первый и последний день периода. | test_pricing.py | PricingServiceTest.java |
| TC-14 | 10 км — зона Z1, 10,5 км — Z2, 53,2 км — Z3 + 4 км. | test_pricing.py | PricingServiceTest.java |
| TC-15 | от 150 000 руб. со скидкой доставка бесплатна. | test_pricing.py | PricingServiceTest.java |
| TC-16 | без лифта: 250 руб. x (этаж - 1) x число предметов. | test_pricing.py | PricingServiceTest.java |
| TC-17 | сборка дешевле минимума — берется минимум 1 500 руб. | test_pricing.py | PricingServiceTest.java |
| TC-18 | сборка 10 % от 15 206,65 = 1 520,665 -> 1 520,67 руб. | test_pricing.py | PricingServiceTest.java |
| TC-19 | отрицательное количество не должно давать скидку к итогу. | test_pricing.py | PricingServiceTest.java |
| TC-20 | промокод без учета регистра; неизвестный — ошибка. | test_pricing.py | PricingServiceTest.java |
| TC-21 | 04.11 выходной, 05.11 занято, 06.11 свободна BR-2. | test_delivery.py | DeliveryPlannerTest.java |
| TC-22 | зону Z3 обслуживает только BR-2. | test_delivery.py | DeliveryPlannerTest.java |
| TC-23 | шестой заказ на день уходит на следующий день. | test_delivery.py | DeliveryPlannerTest.java |
| TC-24 | зону никто не обслуживает — слот не найден. | test_delivery.py | DeliveryPlannerTest.java |
| TC-25 | вложенные объекты, массивы, числа, логические значения и null |  | JsonReaderTest.java |
| TC-26 | escape-последовательности и кириллица |  | JsonReaderTest.java |
| TC-27 | некорректный JSON — понятная ошибка с позицией |  | JsonReaderTest.java |
| TC-28 | сценарий выводит итог 121 699,75 и слот 08.11.2026. | test_main.py | AppTest.java |
| TC-29 | заказ без позиций — ошибка ввода. | test_reservation.py | ReservationServiceTest.java |
| TC-30 | отрицательное расстояние доставки — ошибка ввода. | test_pricing.py | PricingServiceTest.java |

Запуск: `python3 -m unittest discover -s tests -v` и `cd java && mvn test`.
