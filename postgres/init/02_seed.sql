TRUNCATE TABLE accounts CASCADE;

COPY accounts FROM '/docker-entrypoint-initdb.d/seed_data/accounts.csv' CSV HEADER;
COPY products FROM '/docker-entrypoint-initdb.d/seed_data/products.csv' CSV HEADER;
COPY promotions FROM '/docker-entrypoint-initdb.d/seed_data/promotions.csv' CSV HEADER;
COPY checkouts FROM '/docker-entrypoint-initdb.d/seed_data/checkouts.csv' CSV HEADER;
COPY applies FROM '/docker-entrypoint-initdb.d/seed_data/applies.csv' CSV HEADER;
COPY bought_items FROM '/docker-entrypoint-initdb.d/seed_data/bought_items.csv' CSV HEADER;

SELECT setval(
               pg_get_serial_sequence('applies', 'id'),
               COALESCE(MAX(id), 0) + 1,
               false
       )
FROM applies;

SELECT setval(
               pg_get_serial_sequence('bought_items', 'id'),
               COALESCE(MAX(id), 0) + 1,
               false
       )
FROM bought_items;