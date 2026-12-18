-- 1. Create Tables inside mmqr_mall
CREATE TABLE IF NOT EXISTS category (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS product (
    id BIGSERIAL PRIMARY KEY,
    category_id BIGINT NOT NULL REFERENCES category(id),
    name VARCHAR(150) NOT NULL,
    description TEXT,
    price_mmk BIGINT NOT NULL,
    in_stock BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS customer_order (
    id BIGSERIAL PRIMARY KEY,
    product_id BIGINT NOT NULL REFERENCES product(id),
    amount_mmk BIGINT NOT NULL,
    email VARCHAR(150) NOT NULL,
    country VARCHAR(100) NOT NULL,
    terms_accepted BOOLEAN NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 2. Seed Categories (Game Pin & Mahar Pin)
INSERT INTO category (name) VALUES
    ('Game Pin'),
    ('Mahar Pin')
ON CONFLICT (name) DO NOTHING;

-- 3. Seed Sample Products (4 items in MMK, at least 1 out of stock)
INSERT INTO product (category_id, name, description, price_mmk, in_stock)
SELECT c.id, v.name, v.description, v.price_mmk, v.in_stock
FROM (
    VALUES
        ('Game Pin', 'Mobile Legend 86 Diamonds', 'Instant digital game pin code', 5500::BIGINT, TRUE),
        ('Game Pin', 'PUBG UC 60 Pack', 'Digital game voucher pin', 4200::BIGINT, TRUE),
        ('Mahar Pin', 'Mahar Pin 10,000 MMK', 'Prepaid digital pin code', 10000::BIGINT, TRUE),
        ('Mahar Pin', 'Mahar Pin 50,000 MMK', 'Currently out of stock pin', 50000::BIGINT, FALSE)
) AS v(category_name, name, description, price_mmk, in_stock)
JOIN category c ON c.name = v.category_name
WHERE NOT EXISTS (
    SELECT 1 FROM product p WHERE p.name = v.name
);