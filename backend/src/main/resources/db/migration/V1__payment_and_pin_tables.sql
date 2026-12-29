-- IF NOT EXISTS keeps this safe when the tables were already created
-- by an earlier run against the same 'mall' database.

CREATE TABLE IF NOT EXISTS payment (
    id          BIGSERIAL PRIMARY KEY,
    order_id    BIGINT       NOT NULL UNIQUE,
    qr_payload  VARCHAR(1000),
    status      VARCHAR(20)  NOT NULL,
    paid_at     TIMESTAMP
);

CREATE TABLE IF NOT EXISTS pin_delivery (
    id          BIGSERIAL PRIMARY KEY,
    order_id    BIGINT       NOT NULL,
    channel     VARCHAR(20)  NOT NULL,
    pin_code    VARCHAR(50)  NOT NULL,
    status      VARCHAR(20)  NOT NULL,
    created_at  TIMESTAMP    NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_pin_delivery_order_id ON pin_delivery (order_id);
