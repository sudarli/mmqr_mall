-- Combined migration for Mall and QR payment tables
-- Mall tables: category, product, customer_order
-- QR payment tables: payment, pin_delivery

CREATE TABLE IF NOT EXISTS category (
    id   BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS product (
    id           BIGSERIAL PRIMARY KEY,
    category_id  BIGINT       NOT NULL REFERENCES category (id),
    name         VARCHAR(200) NOT NULL,
    description  TEXT,
    price_mmk    NUMERIC(12,2) NOT NULL,
    in_stock     BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS customer_order (
    id              BIGSERIAL PRIMARY KEY,
    product_id      BIGINT        NOT NULL REFERENCES product (id),
    amount_mmk      NUMERIC(12,2) NOT NULL,
    email           VARCHAR(200)  NOT NULL,
    country         VARCHAR(50),
    terms_accepted  BOOLEAN       NOT NULL,
    status          VARCHAR(20)   NOT NULL,
    created_at      TIMESTAMP     NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS payment (
    id          BIGSERIAL PRIMARY KEY,
    order_id    BIGINT       NOT NULL UNIQUE REFERENCES customer_order (id),
    qr_payload  VARCHAR(1000),
    status      VARCHAR(20)  NOT NULL,
    paid_at     TIMESTAMP
);

CREATE TABLE IF NOT EXISTS pin_delivery (
    id          BIGSERIAL PRIMARY KEY,
    order_id    BIGINT       NOT NULL REFERENCES customer_order (id),
    channel     VARCHAR(20)  NOT NULL,
    pin_code    VARCHAR(50)  NOT NULL,
    status      VARCHAR(20)  NOT NULL,
    created_at  TIMESTAMP    NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_pin_delivery_order_id ON pin_delivery (order_id);

-- Seed: two categories, five products (one out of stock).
INSERT INTO category (id, name) VALUES
  (1, 'Game Pin'),
  (2, 'Mahar Pin')
ON CONFLICT (id) DO NOTHING;

INSERT INTO product (id, category_id, name, description, price_mmk, in_stock) VALUES
  (1, 1, 'PUBG Mobile UC (60 UC)',           '60 PUBG Mobile Unknown Cash top-up voucher for the Myanmar region.', 8500,  true),
  (2, 1, 'Mobile Legends Diamonds (86)',     '86 Mobile Legends diamonds voucher, demo sample product.',               5000,  true),
  (3, 1, 'Razer Gold PIN (Demo)',            'Demo Razer Gold PIN product. Currently out of stock.',                 10000, false),
  (4, 2, 'Mahar Pin Voucher 5,000 MMK',      'Mahar Pin voucher worth 5,000 MMK.',                                   5000,  true),
  (5, 2, 'Mahar Pin Voucher 10,000 MMK',     'Mahar Pin voucher worth 10,000 MMK.',                                  10000, true)
ON CONFLICT (id) DO NOTHING;

-- Repair sequences for tables that may have been seeded with explicit ids.
DO $$
BEGIN
  IF EXISTS (SELECT 1 FROM pg_class WHERE relname = 'category_id_seq') THEN
    PERFORM setval('category_id_seq', GREATEST((SELECT MAX(id) FROM category), 1));
  END IF;
  IF EXISTS (SELECT 1 FROM pg_class WHERE relname = 'product_id_seq') THEN
    PERFORM setval('product_id_seq', GREATEST((SELECT MAX(id) FROM product), 1));
  END IF;
  IF EXISTS (SELECT 1 FROM pg_class WHERE relname = 'customer_order_id_seq') THEN
    PERFORM setval('customer_order_id_seq', GREATEST((SELECT MAX(id) FROM customer_order), 1));
  END IF;
  IF EXISTS (SELECT 1 FROM pg_class WHERE relname = 'payment_id_seq') THEN
    PERFORM setval('payment_id_seq', GREATEST((SELECT MAX(id) FROM payment), 1));
  END IF;
  IF EXISTS (SELECT 1 FROM pg_class WHERE relname = 'pin_delivery_id_seq') THEN
    PERFORM setval('pin_delivery_id_seq', GREATEST((SELECT MAX(id) FROM pin_delivery), 1));
  END IF;
END $$;
