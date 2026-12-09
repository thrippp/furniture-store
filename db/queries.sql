-- Запросы к физической модели, соответствующие операциям процесса.
SET search_path TO furniture;

-- A1. Подбор: серые диваны шириной до 2300 мм и не дороже 60 000 руб.
SELECT p.article, p.name, p.width_mm, p.price
FROM product p JOIN category c USING (category_id)
WHERE c.name = 'Диваны' AND p.width_mm <= 2300 AND p.price <= 60000
  AND p.color IN ('серый')
ORDER BY p.price;

-- A21. Свободный остаток стульев CH-501 по складам в порядке приоритета.
SELECT warehouse_code, quantity, reserved, free_qty
FROM v_stock_free WHERE article = 'CH-501' ORDER BY priority;

-- A22. Бланк заказа: позиции и итоги.
SELECT name, quantity, sale_price, percent, net_amount
FROM v_order_lines WHERE order_no = '20261103-001';

SELECT o.order_no, o.goods_total - o.discount_total AS goods_net,
       d.delivery_cost + d.lifting_cost + d.assembly_cost AS services, o.total,
       o.total = o.goods_total - o.discount_total + d.delivery_cost
                 + d.lifting_cost + d.assembly_cost AS total_ok
FROM customer_order o JOIN delivery d USING (order_no);

-- A23. Загрузка бригад и заявки поставщикам.
SELECT * FROM v_crew_load ORDER BY delivery_date, crew_code;
SELECT r.request_id, r.supplier_code, r.expected_on, i.article, i.quantity
FROM supplier_request r JOIN supplier_request_item i USING (request_id);
