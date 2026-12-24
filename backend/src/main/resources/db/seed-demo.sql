-- Demo seed data for the mall DB (qr testing).
-- Safe to re-run: uses fixed ids and ON CONFLICT where possible.
-- Requires mall's tables: category, product, customer_order.

BEGIN;

-- Categories
INSERT INTO category (id, name) VALUES
  (1, 'Game Pin'),
  (2, 'Mahar Pin')
ON CONFLICT (id) DO NOTHING;

-- Products (id, category_id, name, description, price_mmk, in_stock)
INSERT INTO product (id, category_id, name, description, price_mmk, in_stock) VALUES
  (1, 1, 'Free Fire Diamond Card 100', 'Game pin for Free Fire, 100 diamonds.',            1500,  true),
  (2, 1, 'PUBG UC Card 60',         'Game pin for PUBG Mobile, 60 UC.',                  2500,  true),
  (3, 1, 'Mobile Legends Diamond 86','Game pin for Mobile Legends, 86 diamonds.',         3000,  true),
  (4, 2, 'Mahar Pay Card 5K',       'Mahar Pin top-up card, MMK 5,000 value.',           5000,  true),
  (5, 2, 'Mahar Pay Card 10K',      'Mahar Pin top-up card, MMK 10,000 value.',         10000,  true),
  (6, 2, 'Mahar Pay Card 50K',      'Mahar Pin top-up card, MMK 50,000 value (sold out).',50000, false)
ON CONFLICT (id) DO NOTHING;

-- Demo orders. status: DRAFT = ready for payment flow,
-- PAID = already paid (QR should be rejected), CANCELLED = abandoned.
INSERT INTO customer_order (id, product_id, amount_mmk, email, country, terms_accepted, status, created_at) VALUES
  (1, 1,  1500,  'aung@mail.com',    'Myanmar', true, 'DRAFT',     now() - interval '2 hours'),
  (2, 2,  2500,  'su@mail.com',      'Myanmar', true, 'DRAFT',     now() - interval '1 hour'),
  (3, 4,  5000,  'kyaw@mail.com',    'Myanmar', true, 'DRAFT',     now() - interval '30 minutes'),
  (4, 5, 10000,  'may@mail.com',     'Myanmar', true, 'DRAFT',     now() - interval '10 minutes'),
  (5, 3,  3000,  'htet@mail.com',    'Myanmar', true, 'PAID',      now() - interval '3 hours'),
  (6, 6, 50000,  'zin@mail.com',     'Myanmar', true, 'CANCELLED', now() - interval '5 hours')
ON CONFLICT (id) DO NOTHING;

COMMIT;

-- What to test:
--   /orders/1/confirm  DRAFT  -> full happy path
--   /orders/2/confirm  DRAFT  -> try Simulate Failed Payment
--   /orders/3/confirm  DRAFT  -> Cancel path
--   /orders/4/confirm  DRAFT  -> second happy path (different QR payload)
--   /orders/5/qr       PAID   -> should redirect to success / 409 from API
--   /orders/6/qr       CANCELLED order -> payment can still be created (order unpaid)
