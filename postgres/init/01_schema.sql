-- MAIN TABLES
CREATE TABLE accounts
(
    id       TEXT PRIMARY KEY,
    username TEXT UNIQUE,
    password TEXT,
    roles    TEXT[]
);

CREATE TABLE checkouts
(
    id         TEXT PRIMARY KEY,
    account_id TEXT REFERENCES accounts (id),
    total      BIGINT
);

CREATE TABLE products
(
    id                    TEXT PRIMARY KEY,
    name                  TEXT,
    price                 INTEGER,
    quantity              INTEGER,
    rating_score          FLOAT4,
    rating_count          INTEGER,
    selling_count         INTEGER,
    account_id            TEXT REFERENCES accounts (id),
    created_at            TIMESTAMPTZ,
    selling_score         FLOAT4 DEFAULT 0.0,
    sale_score            FLOAT4 DEFAULT 0.0,
    quantity_submitted_at TIMESTAMPTZ
);

CREATE TABLE promotions
(
    id         TEXT PRIMARY KEY,
    value      SMALLINT,
    valid_from TIMESTAMPTZ,
    valid_to   TIMESTAMPTZ,
    type       TEXT,
    account_id TEXT REFERENCES accounts (id)
);

CREATE TABLE bought_items
(
    id             BIGSERIAL PRIMARY KEY,
    checkout_id    TEXT REFERENCES checkouts (id),
    product_id     TEXT REFERENCES products (id),
    product_name   TEXT,
    quantity       SMALLINT,
    bare_price     INT,
    promotion_id   TEXT REFERENCES promotions (id),
    discount_value SMALLINT
);

CREATE EXTENSION IF NOT EXISTS btree_gist;

CREATE TABLE applies
(
    id           BIGSERIAL PRIMARY KEY,
    product_id   TEXT REFERENCES products (id),
    promotion_id TEXT REFERENCES promotions (id),
    --denormalized for ensuring non-overlapping valid duration constraint on each product
    valid_from   TIMESTAMPTZ,
    valid_to     TIMESTAMPTZ,
    EXCLUDE USING gist (
        product_id WITH =,
        tstzrange(valid_from, valid_to, '[)') WITH &&
        )
);

CREATE TABLE cart_items
(
    account_id   TEXT REFERENCES accounts (id),
    product_id   TEXT REFERENCES products (id),
    quantity     SMALLINT,
    promotion_id TEXT REFERENCES promotions (id),
    PRIMARY KEY (account_id, product_id)
);

CREATE EXTENSION IF NOT EXISTS vector;

CREATE INDEX CONCURRENTLY idx_checkouts_account_id ON checkouts (account_id);
CREATE INDEX CONCURRENTLY idx_bought_items_checkout_id ON bought_items (checkout_id);
CREATE INDEX CONCURRENTLY idx_bought_items_checkout_id_product ON bought_items (checkout_id) INCLUDE (product_id);
CREATE INDEX CONCURRENTLY idx_products_product_id ON products (id);
CREATE INDEX CONCURRENTLY idx_promotions_promotion_id ON promotions (id);
CREATE INDEX idx_applies_promotion_id ON applies (promotion_id);
CREATE INDEX idx_applies_product_id ON applies (product_id);
CREATE INDEX idx_products_selling_score ON products (selling_score DESC, id ASC);
CREATE INDEX idx_products_sale_score ON products (sale_score DESC, id ASC);