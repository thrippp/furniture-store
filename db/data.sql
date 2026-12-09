-- Сформировано db/json_to_sql.py из data/*.json.
SET search_path TO furniture;

INSERT INTO category (category_id, name) VALUES
  (1, 'Диваны'),
  (2, 'Кровати'),
  (3, 'Шкафы'),
  (4, 'Столы'),
  (5, 'Стулья'),
  (6, 'Комоды');

INSERT INTO supplier (supplier_code, name, lead_days) VALUES
  ('SUP-1', 'ООО «Мебельная фабрика Неаполь»', 14),
  ('SUP-2', 'ООО «Сканди Мебель»', 10),
  ('SUP-3', 'АО «Корпусная мебель»', 7),
  ('SUP-4', 'ООО «Столы и стулья»', 5);

INSERT INTO product (article, category_id, supplier_code, name, material, color, width_mm, depth_mm, height_mm, price, assembly) VALUES
  ('SF-101', 1, 'SUP-1', 'Диван-кровать «Неаполь»', 'велюр', 'серый', 2200, 950, 900, 54990, TRUE),
  ('SF-102', 1, 'SUP-1', 'Диван угловой «Монреаль»', 'рогожка', 'бежевый', 2650, 1650, 880, 72990, TRUE),
  ('SF-103', 1, 'SUP-2', 'Диван прямой «Лофт»', 'экокожа', 'серый', 1900, 900, 850, 41990, FALSE),
  ('SF-104', 1, 'SUP-2', 'Диван-кровать «Сканди»', 'велюр', 'зеленый', 2100, 980, 920, 58490, TRUE),
  ('BD-201', 2, 'SUP-3', 'Кровать «Верона» 160×200', 'ЛДСП', 'дуб сонома', 1720, 2080, 1000, 32990, TRUE),
  ('BD-202', 2, 'SUP-3', 'Кровать с подъемным механизмом «Олимп»', 'велюр', 'серый', 1760, 2150, 1100, 48990, TRUE),
  ('WD-301', 3, 'SUP-3', 'Шкаф-купе «Прайм» трехдверный', 'ЛДСП', 'белый', 1800, 600, 2400, 45990, TRUE),
  ('WD-302', 3, 'SUP-4', 'Шкаф распашной «Классика»', 'МДФ', 'орех', 1200, 550, 2100, 29990, TRUE),
  ('WD-303', 3, 'SUP-4', 'Шкаф-купе «Стиль» с зеркалом', 'ЛДСП', 'серый', 2000, 620, 2400, 52990, TRUE),
  ('TB-401', 4, 'SUP-4', 'Стол обеденный раздвижной «Модена»', 'массив березы', 'орех', 1400, 850, 750, 23990, TRUE),
  ('TB-402', 4, 'SUP-3', 'Стол письменный «Студент»', 'ЛДСП', 'белый', 1200, 600, 750, 9990, TRUE),
  ('CH-501', 5, 'SUP-4', 'Стул «Лагуна»', 'велюр', 'серый', 460, 540, 900, 5490, FALSE),
  ('CH-502', 5, 'SUP-4', 'Стул «Венский»', 'массив бука', 'орех', 420, 500, 880, 6990, FALSE),
  ('CM-601', 6, 'SUP-3', 'Комод «Мира» четыре ящика', 'ЛДСП', 'дуб сонома', 800, 420, 950, 12490, TRUE);

INSERT INTO promotion (promotion_code, category_id, name, percent, start_date, end_date) VALUES
  ('AK-SOFA', 1, 'Осенняя скидка на диваны', 15, '2026-10-01', '2026-11-30'),
  ('AK-CHAIR', 5, 'Стулья к обеденной группе', 10, '2026-11-01', '2026-11-15');

INSERT INTO promo_code (code, percent) VALUES
  ('TC10', 10),
  ('WELCOME5', 5);

INSERT INTO service_tariff (tariff_code, name, value) VALUES
  ('extra_km_price', 'Доставка: за километр сверх последней зоны', 60),
  ('free_delivery_from', 'Порог бесплатной доставки', 150000),
  ('lift_floor_item_price', 'Подъем без лифта: за предмет и этаж', 250),
  ('lift_elevator_item_price', 'Подъем на лифте: за предмет', 500),
  ('assembly_rate', 'Сборка: доля от стоимости товаров', 0.1),
  ('assembly_min', 'Сборка: минимальная стоимость', 1500);

INSERT INTO warehouse (warehouse_code, name, priority, lead_days) VALUES
  ('WH-0', 'Склад магазина в ТЦ', 0, 0),
  ('WH-1', 'Распределительный центр (Химки)', 1, 2);

INSERT INTO delivery_zone (zone_code, name, max_km, price) VALUES
  ('Z1', 'до 10 км от ТЦ', 10, 990),
  ('Z2', 'от 10 до 30 км', 30, 1990),
  ('Z3', 'от 30 до 50 км', 50, 2990);

INSERT INTO crew (crew_code, name, capacity) VALUES
  ('BR-1', 'Бригада доставки и сборки № 1', 3),
  ('BR-2', 'Бригада доставки и сборки № 2', 2);

INSERT INTO crew_zone (crew_code, zone_code) VALUES
  ('BR-1', 'Z1'),
  ('BR-1', 'Z2'),
  ('BR-2', 'Z1'),
  ('BR-2', 'Z2'),
  ('BR-2', 'Z3');

INSERT INTO day_off (day, reason) VALUES
  ('2026-11-04', 'Нерабочий праздничный день');

INSERT INTO stock_item (warehouse_code, article, quantity, reserved) VALUES
  ('WH-0', 'SF-101', 1, 1),
  ('WH-1', 'SF-101', 4, 1),
  ('WH-0', 'SF-103', 1, 1),
  ('WH-1', 'SF-104', 2, 0),
  ('WH-1', 'BD-201', 3, 0),
  ('WH-0', 'WD-301', 0, 0),
  ('WH-1', 'WD-301', 2, 2),
  ('WH-1', 'WD-303', 1, 0),
  ('WH-0', 'TB-401', 1, 0),
  ('WH-1', 'TB-401', 3, 0),
  ('WH-0', 'CH-501', 2, 2),
  ('WH-1', 'CH-501', 1, 1),
  ('WH-1', 'CM-601', 5, 2);

INSERT INTO customer (customer_id, full_name, phone) VALUES
  (1, 'Иванова Мария Сергеевна', '+7 (900) 000-00-00');

INSERT INTO employee (employee_id, full_name, position) VALUES
  (1, 'Петров И. А.', 'продавец-консультант');

INSERT INTO customer_order (order_no, customer_id, employee_id, order_date, status, promo_code, goods_total, discount_total, total) VALUES
  ('20261103-001', 1, 1, '2026-11-03', 'оплачен', 'TC10', 122940.0, 15043.5, 121699.75);

INSERT INTO order_item (order_no, article, quantity, sale_price, percent) VALUES
  ('20261103-001', 'SF-101', 1, 54990, 15),
  ('20261103-001', 'WD-301', 1, 45990, 10),
  ('20261103-001', 'CH-501', 4, 5490, 10);

INSERT INTO item_reservation (order_no, article, warehouse_code, quantity, ready_date) VALUES
  ('20261103-001', 'SF-101', 'WH-0', 1, '2026-11-03'),
  ('20261103-001', 'WD-301', 'WH-1', 1, '2026-11-05'),
  ('20261103-001', 'CH-501', 'WH-0', 2, '2026-11-03'),
  ('20261103-001', 'CH-501', 'WH-1', 1, '2026-11-05');

INSERT INTO payment (order_no, paid_at, amount, method, receipt_no) VALUES
  ('20261103-001', '2026-11-03 15:20', 121699.75, 'карта', '0001');

INSERT INTO delivery (order_no, zone_code, crew_code, address, distance_km, delivery_date, floor, elevator, assembly, delivery_cost, lifting_cost, assembly_cost) VALUES
  ('20261103-001', 'Z2', 'BR-1', 'г. Москва, ул. Примерная, д. 1, кв. 70', 18, '2026-11-08', 7, TRUE, TRUE, 1990.0, 3000.0, 8813.25);

INSERT INTO supplier_request (request_id, supplier_code, created_on, expected_on) VALUES
  (1, 'SUP-4', '2026-11-03', '2026-11-08');

INSERT INTO supplier_request_item (request_id, article, order_no, quantity) VALUES
  (1, 'CH-501', '20261103-001', 1);

DO $$ BEGIN PERFORM setval(pg_get_serial_sequence('customer', 'customer_id'), (SELECT max(customer_id) FROM customer)); END $$;
DO $$ BEGIN PERFORM setval(pg_get_serial_sequence('employee', 'employee_id'), (SELECT max(employee_id) FROM employee)); END $$;
DO $$ BEGIN PERFORM setval(pg_get_serial_sequence('supplier_request', 'request_id'), (SELECT max(request_id) FROM supplier_request)); END $$;
DO $$ BEGIN PERFORM setval(pg_get_serial_sequence('category', 'category_id'), (SELECT max(category_id) FROM category)); END $$;
