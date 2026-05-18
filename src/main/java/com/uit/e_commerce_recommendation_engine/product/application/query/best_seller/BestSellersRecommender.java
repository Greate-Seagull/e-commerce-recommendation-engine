package com.uit.e_commerce_recommendation_engine.product.application.query.best_seller;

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
public class BestSellersRecommender implements Recommender<JpaSummarizedProduct> {
    private final NamedParameterJdbcTemplate jdbcTemplate;

    private CursorTrackingIterator<BestSoldProduct> bestSoldProducts;

    public BestSellersRecommender(NamedParameterJdbcTemplate jdbcTemplate) {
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
        return bestSoldProducts.getCursor();
    }

    @Override
    public Cursor createCursor() {
        return new Cursor(Float.MAX_VALUE);
    }

    @Override
    public void load(Optional<String> accountId, Optional<CompositeCursor> guide, float sizePerWeight) {
        Cursor cursor = guide.map(v -> v.getCursor(this.getName())).orElse(this.createCursor());
        this.load(accountId, cursor, sizePerWeight);
    }

    @Override
    public void load(Optional<String> accountId, Cursor cursor, float sizePerWeight) {
        Object raw = cursor.getCurrent();
        float last = Float.parseFloat(raw.toString());
        System.out.println(this.getName() + ": " + last);

        float rawSize = sizePerWeight * this.getWeight();
        int slotSize = (int) Math.ceil(rawSize);

        this.bestSoldProducts = new CursorTrackingIterator<>(
                cursor,
                this.fetch(last, slotSize).iterator()
        );
    }

    @Override
    public Iterator<JpaSummarizedProduct> getItems() {
        return StreamSupport.stream(Spliterators.spliteratorUnknownSize(bestSoldProducts, Spliterator.ORDERED), false)
                .map(JpaSummarizedProduct.class::cast)
                .iterator();
    }

    private List<BestSoldProduct> fetch(float cursor, int slotSize) {
        String sql = """
                SELECT products.id,
                       products.name,
                       products.quantity,
                       products.price,
                       products.rating_score,
                       products.rating_count,
                       products.selling_count,
                       products.selling_score
                FROM products
                WHERE products.selling_score < :lastSellingScore
                ORDER BY products.selling_score DESC
                LIMIT :limit
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("lastSellingScore", cursor)
                .addValue("limit", slotSize);
        return this.jdbcTemplate.query(
                sql,
                params,
                new DataClassRowMapper<>(BestSoldProduct.class)
        );
    }
}
