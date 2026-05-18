package com.uit.e_commerce_recommendation_engine.product.application.query.collaborative_filtered;

import com.uit.e_commerce_recommendation_engine.product.application.query.cursor_based.Cursor;
import com.uit.e_commerce_recommendation_engine.product.application.query.cursor_based.CursorTrackingIterator;
import com.uit.e_commerce_recommendation_engine.product.application.query.cursor_based.CompositeCursor;
import com.uit.e_commerce_recommendation_engine.product.application.port.Recommender;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.JpaSummarizedProduct;
import org.springframework.context.annotation.Scope;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.StreamSupport;

@Component
@Scope("prototype")
public class CollaborativeRecommender implements Recommender<JpaSummarizedProduct> {
    private final NamedParameterJdbcTemplate jdbcTemplate;

    private CursorTrackingIterator<CollaborativeProduct> products;

    public CollaborativeRecommender(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public int getWeight() {
        return 1;
    }

    @Override
    public String getName() {
        return getClass().getSimpleName();
    }

    @Override
    public Cursor getCursor() {
        return products.getCursor();
    }

    @Override
    public Cursor createCursor() {
        return new Cursor("00000000-0000-0000-0000-000000000000");
    }

    @Override
    public void load(Optional<String> accountId, Optional<CompositeCursor> guide, float sizePerWeight) {
        Cursor cursor = guide.map(v -> v.getCursor(this.getName())).orElse(this.createCursor());
        this.load(accountId, cursor, sizePerWeight);
    }

    @Override
    public void load(Optional<String> accountId, Cursor cursor, float sizePerWeight) {
        if (accountId.isEmpty()) {
            this.products = new CursorTrackingIterator<>(
                    cursor,
                    Collections.emptyIterator()
            );
            return;
        }

        Object raw = cursor.getCurrent();
        String last = raw.toString();
        System.out.println(this.getName() + ": " + last);

        float rawSize = sizePerWeight * this.getWeight();
        int slotSize = (int) Math.ceil(rawSize);

        this.products = new CursorTrackingIterator<>(
                cursor,
                this.fetch(accountId.get(), last, slotSize).iterator()
        );
    }

    @Override
    public Iterator<JpaSummarizedProduct> getItems() {
        return StreamSupport.stream(Spliterators.spliteratorUnknownSize(products, Spliterator.ORDERED), false)
                .map(JpaSummarizedProduct.class::cast)
                .iterator();
    }

    private List<CollaborativeProduct> fetch(String accountId, String cursor, int slotSize) {
        String sql = """
                SELECT products.id,
                       products.name,
                       products.quantity,
                       products.price,
                       products.rating_score,
                       products.rating_count,
                       products.selling_count
                FROM products
                JOIN (
                    SELECT recommendations.product_id
                    FROM recommendations
                    WHERE recommendations.account_id = :accountId
                ) AS rec ON rec.product_id = products.id
                WHERE products.id > :lastId
                ORDER BY products.id
                LIMIT :limit
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("accountId", accountId)
                .addValue("lastId", cursor)
                .addValue("limit", slotSize);
        return this.jdbcTemplate.query(
                sql,
                params,
                new DataClassRowMapper<>(CollaborativeProduct.class)
        );
    }
}
