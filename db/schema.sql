-- Физическая модель данных мебельного магазина в ТЦ (PostgreSQL 16).
-- Таблицы соответствуют сущностям логической модели IDEF1X; добавлены таблицы,
-- появившиеся при физическом проектировании: промокоды, зоны бригад, выходные дни,
-- тарифы услуг, резервы позиций на складах, заявки поставщикам и их позиции.

SET client_min_messages = warning;
DROP SCHEMA IF EXISTS furniture CASCADE;
CREATE SCHEMA furniture;
SET search_path TO furniture;

-- ---------------------------------------------------------------- справочники
CREATE TABLE category (
    category_id   SMALLSERIAL PRIMARY KEY,
    name          VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE supplier (
    supplier_code VARCHAR(10) PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    inn           CHAR(10) UNIQUE CHECK (inn ~ '^[0-9]{10}$'),
    phone         VARCHAR(20),
    lead_days     SMALLINT NOT NULL CHECK (lead_days >= 0)
);

CREATE TABLE product (
    article       VARCHAR(10) PRIMARY KEY,
    category_id   SMALLINT NOT NULL REFERENCES category ON UPDATE CASCADE ON DELETE RESTRICT,
    supplier_code VARCHAR(10) NOT NULL REFERENCES supplier ON UPDATE CASCADE ON DELETE RESTRICT,
    name          VARCHAR(100) NOT NULL,
    material      VARCHAR(50) NOT NULL,
    color         VARCHAR(30) NOT NULL,
    width_mm      SMALLINT NOT NULL CHECK (width_mm > 0),
    depth_mm      SMALLINT NOT NULL CHECK (depth_mm > 0),
    height_mm     SMALLINT NOT NULL CHECK (height_mm > 0),
    price         NUMERIC(12, 2) NOT NULL CHECK (price >= 0),
    assembly      BOOLEAN NOT NULL DEFAULT FALSE
);
CREATE INDEX product_category_idx ON product (category_id, price);
CREATE INDEX product_supplier_idx ON product (supplier_code);

CREATE TABLE promotion (
    promotion_code VARCHAR(20) PRIMARY KEY,
    category_id    SMALLINT NOT NULL REFERENCES category ON DELETE CASCADE,
    name           VARCHAR(100) NOT NULL,
    percent        NUMERIC(5, 2) NOT NULL CHECK (percent BETWEEN 0 AND 100),
    start_date     DATE NOT NULL,
    end_date       DATE NOT NULL,
    CHECK (end_date >= start_date)
);
CREATE INDEX promotion_category_idx ON promotion (category_id, start_date, end_date);

CREATE TABLE promo_code (
    code          VARCHAR(20) PRIMARY KEY CHECK (code = upper(code)),
    percent       NUMERIC(5, 2) NOT NULL CHECK (percent BETWEEN 0 AND 100),
    active        BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE service_tariff (
    tariff_code   VARCHAR(30) PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    value         NUMERIC(12, 2) NOT NULL CHECK (value >= 0)
);

-- ---------------------------------------------------------------- склады
CREATE TABLE warehouse (
    warehouse_code VARCHAR(10) PRIMARY KEY,
    name           VARCHAR(100) NOT NULL,
    address        VARCHAR(200),
    priority       SMALLINT NOT NULL UNIQUE CHECK (priority >= 0),
    lead_days      SMALLINT NOT NULL CHECK (lead_days >= 0)
);

CREATE TABLE stock_item (
    warehouse_code VARCHAR(10) NOT NULL REFERENCES warehouse ON DELETE CASCADE,
    article        VARCHAR(10) NOT NULL REFERENCES product ON DELETE CASCADE,
    quantity       INTEGER NOT NULL CHECK (quantity >= 0),
    reserved       INTEGER NOT NULL DEFAULT 0 CHECK (reserved >= 0),
    PRIMARY KEY (warehouse_code, article),
    CHECK (reserved <= quantity)
);
CREATE INDEX stock_item_article_idx ON stock_item (article);

-- ---------------------------------------------------------------- участники
CREATE TABLE customer (
    customer_id   SERIAL PRIMARY KEY,
    full_name     VARCHAR(150) NOT NULL,
    phone         VARCHAR(20) NOT NULL,
    email         VARCHAR(100) CHECK (email LIKE '%_@_%')
);
CREATE INDEX customer_phone_idx ON customer (phone);

CREATE TABLE employee (
    employee_id   SERIAL PRIMARY KEY,
    full_name     VARCHAR(150) NOT NULL,
    position      VARCHAR(50) NOT NULL
                  CHECK (position IN ('продавец-консультант', 'кассир', 'кладовщик', 'управляющий')),
    phone         VARCHAR(20)
);

-- ---------------------------------------------------------------- заказ
CREATE TABLE customer_order (
    order_no       VARCHAR(20) PRIMARY KEY,
    customer_id    INTEGER NOT NULL REFERENCES customer ON DELETE RESTRICT,
    employee_id    INTEGER NOT NULL REFERENCES employee ON DELETE RESTRICT,
    order_date     DATE NOT NULL DEFAULT CURRENT_DATE,
    status         VARCHAR(20) NOT NULL DEFAULT 'оформлен'
                   CHECK (status IN ('оформлен', 'оплачен', 'комплектуется', 'доставлен', 'отменен')),
    promo_code     VARCHAR(20) REFERENCES promo_code ON DELETE SET NULL,
    goods_total    NUMERIC(12, 2) NOT NULL CHECK (goods_total >= 0),
    discount_total NUMERIC(12, 2) NOT NULL CHECK (discount_total >= 0),
    total          NUMERIC(12, 2) NOT NULL CHECK (total >= 0),
    CHECK (discount_total <= goods_total)
);
CREATE INDEX customer_order_customer_idx ON customer_order (customer_id);
CREATE INDEX customer_order_date_idx ON customer_order (order_date);

CREATE TABLE order_item (
    order_no       VARCHAR(20) NOT NULL REFERENCES customer_order ON DELETE CASCADE,
    article        VARCHAR(10) NOT NULL REFERENCES product ON DELETE RESTRICT,
    quantity       INTEGER NOT NULL CHECK (quantity > 0),
    sale_price     NUMERIC(12, 2) NOT NULL CHECK (sale_price >= 0),
    percent        NUMERIC(5, 2) NOT NULL DEFAULT 0 CHECK (percent BETWEEN 0 AND 100),
    PRIMARY KEY (order_no, article)
);

-- Позиция может резервироваться на нескольких складах (например, 2 шт. в магазине
-- и 1 шт. в РЦ), поэтому склад отгрузки вынесен из позиции заказа в эту таблицу.
CREATE TABLE item_reservation (
    order_no       VARCHAR(20) NOT NULL,
    article        VARCHAR(10) NOT NULL,
    warehouse_code VARCHAR(10) NOT NULL REFERENCES warehouse ON DELETE RESTRICT,
    quantity       INTEGER NOT NULL CHECK (quantity > 0),
    ready_date     DATE NOT NULL,
    PRIMARY KEY (order_no, article, warehouse_code),
    FOREIGN KEY (order_no, article) REFERENCES order_item ON DELETE CASCADE
);

CREATE TABLE payment (
    payment_id     SERIAL PRIMARY KEY,
    order_no       VARCHAR(20) NOT NULL REFERENCES customer_order ON DELETE RESTRICT,
    paid_at        TIMESTAMP NOT NULL DEFAULT now(),
    amount         NUMERIC(12, 2) NOT NULL CHECK (amount > 0),
    method         VARCHAR(20) NOT NULL CHECK (method IN ('наличные', 'карта', 'СБП', 'кредит')),
    receipt_no     VARCHAR(30) UNIQUE
);
CREATE INDEX payment_order_idx ON payment (order_no);

-- ---------------------------------------------------------------- доставка
CREATE TABLE delivery_zone (
    zone_code     VARCHAR(5) PRIMARY KEY,
    name          VARCHAR(50) NOT NULL,
    max_km        NUMERIC(6, 1) NOT NULL UNIQUE CHECK (max_km > 0),
    price         NUMERIC(10, 2) NOT NULL CHECK (price >= 0)
);

CREATE TABLE crew (
    crew_code     VARCHAR(10) PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    foreman_phone VARCHAR(20),
    capacity      SMALLINT NOT NULL CHECK (capacity > 0)
);

CREATE TABLE crew_zone (
    crew_code     VARCHAR(10) NOT NULL REFERENCES crew ON DELETE CASCADE,
    zone_code     VARCHAR(5) NOT NULL REFERENCES delivery_zone ON DELETE CASCADE,
    PRIMARY KEY (crew_code, zone_code)
);

CREATE TABLE day_off (
    day           DATE PRIMARY KEY,
    reason        VARCHAR(100)
);

CREATE TABLE delivery (
    delivery_id    SERIAL PRIMARY KEY,
    order_no       VARCHAR(20) NOT NULL UNIQUE REFERENCES customer_order ON DELETE CASCADE,
    zone_code      VARCHAR(5) NOT NULL REFERENCES delivery_zone ON DELETE RESTRICT,
    crew_code      VARCHAR(10) REFERENCES crew ON DELETE SET NULL,
    address        VARCHAR(200) NOT NULL,
    distance_km    NUMERIC(6, 1) NOT NULL CHECK (distance_km >= 0),
    delivery_date  DATE NOT NULL,
    floor          SMALLINT NOT NULL DEFAULT 1,
    elevator       BOOLEAN NOT NULL DEFAULT FALSE,
    assembly       BOOLEAN NOT NULL DEFAULT FALSE,
    delivery_cost  NUMERIC(10, 2) NOT NULL DEFAULT 0 CHECK (delivery_cost >= 0),
    lifting_cost   NUMERIC(10, 2) NOT NULL DEFAULT 0 CHECK (lifting_cost >= 0),
    assembly_cost  NUMERIC(10, 2) NOT NULL DEFAULT 0 CHECK (assembly_cost >= 0),
    status         VARCHAR(20) NOT NULL DEFAULT 'запланирована'
                   CHECK (status IN ('запланирована', 'в пути', 'выполнена', 'перенесена'))
);
CREATE INDEX delivery_date_crew_idx ON delivery (delivery_date, crew_code);

-- ---------------------------------------------------------------- заявки поставщикам
CREATE TABLE supplier_request (
    request_id     SERIAL PRIMARY KEY,
    supplier_code  VARCHAR(10) NOT NULL REFERENCES supplier ON DELETE RESTRICT,
    created_on     DATE NOT NULL DEFAULT CURRENT_DATE,
    expected_on    DATE NOT NULL,
    status         VARCHAR(20) NOT NULL DEFAULT 'создана'
                   CHECK (status IN ('создана', 'отправлена', 'получена', 'отменена')),
    CHECK (expected_on >= created_on)
);

CREATE TABLE supplier_request_item (
    request_id     INTEGER NOT NULL REFERENCES supplier_request ON DELETE CASCADE,
    article        VARCHAR(10) NOT NULL REFERENCES product ON DELETE RESTRICT,
    order_no       VARCHAR(20) REFERENCES customer_order ON DELETE SET NULL,
    quantity       INTEGER NOT NULL CHECK (quantity > 0),
    PRIMARY KEY (request_id, article)
);
CREATE INDEX supplier_request_item_order_idx ON supplier_request_item (order_no);

-- ---------------------------------------------------------------- представления
-- Свободный остаток по товарам и складам (для алгоритма резервирования).
CREATE VIEW v_stock_free AS
SELECT s.article, p.name, s.warehouse_code, w.priority,
       s.quantity, s.reserved, s.quantity - s.reserved AS free_qty
FROM stock_item s
JOIN product p USING (article)
JOIN warehouse w USING (warehouse_code);

-- Загрузка бригад по дням (для алгоритма планирования доставки).
CREATE VIEW v_crew_load AS
SELECT d.delivery_date, c.crew_code, c.capacity, count(d.delivery_id) AS booked,
       c.capacity - count(d.delivery_id) AS free_slots
FROM crew c
JOIN delivery d ON d.crew_code = c.crew_code
GROUP BY d.delivery_date, c.crew_code, c.capacity;

-- Бланк заказа: позиции с суммой со скидкой (скидка округляется до копеек).
CREATE VIEW v_order_lines AS
SELECT i.order_no, i.article, p.name, i.quantity, i.sale_price, i.percent,
       i.sale_price * i.quantity
         - round(i.sale_price * i.quantity * i.percent / 100, 2) AS net_amount
FROM order_item i
JOIN product p USING (article);
