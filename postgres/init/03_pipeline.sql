-- COLLABORATIVE RECOMMENDATIONS PIPELINE
-- STAGE 1: Create surrogate id for accounts and products
CREATE
UNLOGGED TABLE surrogate_account_ids
(
    id         BIGSERIAL PRIMARY KEY,
    account_id TEXT UNIQUE REFERENCES accounts (id)
);

CREATE
UNLOGGED TABLE surrogate_product_ids
(
    id         BIGSERIAL PRIMARY KEY,
    product_id TEXT UNIQUE REFERENCES products (id)
);

-- STAGE 2: Denormalize bought items
CREATE
MATERIALIZED VIEW flattened_bought_items AS
SELECT surrogate_account_ids.id   AS surrogate_account_id,
       surrogate_product_ids.id   AS surrogate_product_id,
       SUM(bought_items.quantity) AS quantity
FROM bought_items
         JOIN checkouts ON checkouts.id = bought_items.checkout_id
         JOIN surrogate_account_ids ON surrogate_account_ids.account_id = checkouts.account_id
         JOIN surrogate_product_ids ON surrogate_product_ids.product_id = bought_items.product_id
GROUP BY surrogate_account_ids.id, surrogate_product_ids.id;

-- STAGE 3: Replaced by Spark ALS
CREATE
UNLOGGED TABLE temp_recommendations
(
    surrogate_account_id BIGSERIAL REFERENCES surrogate_account_ids (id),
    surrogate_product_id BIGSERIAL REFERENCES surrogate_product_ids (id),
    score                FLOAT4,
    PRIMARY KEY (surrogate_account_id, surrogate_product_id)
);

-- STAGE 4: Map from surrogate id to natural id
CREATE
UNLOGGED TABLE recommendations (
    account_id TEXT REFERENCES accounts(id),
    product_id TEXT REFERENCES products(id),
    score FLOAT4,
    PRIMARY KEY (account_id, product_id)
);

CREATE
OR REPLACE PROCEDURE populate_recommendations()
LANGUAGE plpgsql
AS $$
BEGIN
TRUNCATE TABLE recommendations;

INSERT INTO recommendations
SELECT surrogate_account_ids.account_id AS account_id,
       surrogate_product_ids.product_id AS product_id,
       temp_recommendations.score       AS score
FROM temp_recommendations
         JOIN surrogate_account_ids ON surrogate_account_ids.id = temp_recommendations.surrogate_account_id
         JOIN surrogate_product_ids ON surrogate_product_ids.id = temp_recommendations.surrogate_product_id;
END;
$$;

-- HOT SALE PROCESSING PIPELINE
-- STAGE 1: Collect products having latest started promotion
CREATE
MATERIALIZED VIEW latest_applies AS
SELECT DISTINCT
ON (applies.product_id) applies.product_id as product_id,
    applies.promotion_id as promotion_id,
    applies.valid_to as valid_to
FROM applies
WHERE applies.valid_from <= NOW()
ORDER BY applies.product_id, applies.valid_to DESC;

-- STAGE 2: Compute promotion values from collected products
CREATE
MATERIALIZED VIEW product_sale_factors AS
SELECT latest_applies.product_id,
       0 AS promotion_value,
       0 AS promotion_urgency
FROM latest_applies
WHERE latest_applies.valid_to <= NOW()
UNION ALL
SELECT latest_applies.product_id,
       CASE
           WHEN products.price = 0 THEN 0.0
           WHEN promotions.type = 'PERCENTAGE' THEN promotions.value / 100.0
           WHEN promotions.type = 'FIXED' THEN 1.0 * promotions.value / products.price
           ELSE 0.0
           END,
       EXP(- EXTRACT(EPOCH FROM (promotions.valid_to - NOW())) / 3600 / 24 / 5)
FROM latest_applies
         JOIN promotions ON promotions.id = latest_applies.promotion_id
         JOIN products ON products.id = latest_applies.product_id
WHERE latest_applies.valid_to > NOW();

-- STAGE 3: Update main table
UPDATE products
SET sale_score = product_sale_factors.promotion_value * 1
    + product_sale_factors.promotion_urgency * 1 FROM product_sale_factors
WHERE id = product_sale_factors.product_id;

-- BEST SELLERS PIPELINE
UPDATE products
SET selling_score = products.selling_count * (1 - 0.5) / (0.5 * (current_date - created_at::date))
WHERE products.quantity > 0
   OR current_date - products.quantity_submitted_at::date < 7;