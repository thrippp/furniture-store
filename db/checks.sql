-- Проверка ограничений целостности: каждый оператор должен завершиться ошибкой.
SET search_path TO furniture;
\set ON_ERROR_STOP off
-- 1. Резерв больше остатка (CHECK reserved <= quantity)
UPDATE stock_item SET reserved = quantity + 1 WHERE article = 'SF-101' AND warehouse_code = 'WH-0';
-- 2. Неположительное количество в позиции заказа (CHECK quantity > 0)
INSERT INTO order_item VALUES ('20261103-001', 'TB-402', 0, 9990, 0);
-- 3. Товар несуществующей категории (FOREIGN KEY)
INSERT INTO product VALUES ('XX-000', 99, 'SUP-1', 'Тест', 'ЛДСП', 'белый', 100, 100, 100, 1000, FALSE);
-- 4. Удаление товара, который есть в заказе (ON DELETE RESTRICT)
DELETE FROM product WHERE article = 'SF-101';
-- 5. Промокод в нижнем регистре (CHECK code = upper(code))
INSERT INTO promo_code VALUES ('tc20', 20, TRUE);
