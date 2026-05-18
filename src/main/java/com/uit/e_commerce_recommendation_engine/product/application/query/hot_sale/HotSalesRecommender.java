package com.uit.e_commerce_recommendation_engine.product.application.query.hot_sale;

import com.uit.e_commerce_recommendation_engine.product.application.query.cursor_based.Cursor;
import com.uit.e_commerce_recommendation_engine.product.application.query.cursor_based.CursorTrackingIterator;
import com.uit.e_commerce_recommendation_engine.product.application.query.cursor_based.CompositeCursor;
import com.uit.e_commerce_recommendation_engine.product.application.port.Recommender;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.HotSaleProduct;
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
public class HotSalesRecommender implements Recommender<JpaSummarizedProduct> {
    private final NamedParameterJdbcTemplate jdbcTemplate;

    private CursorTrackingIterator<HotSaleProduct> products;

    public HotSalesRecommender(NamedParameterJdbcTemplate jdbcTemplate) {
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

        this.products = new CursorTrackingIterator<>(
                cursor,
                this.fetch(last, slotSize).iterator()
        );
    }

    @Override
    public Iterator<JpaSummarizedProduct> getItems() {
        return StreamSupport.stream(Spliterators.spliteratorUnknownSize(products, Spliterator.ORDERED), false)
                .map(JpaSummarizedProduct.class::cast)
                .iterator();
    }

    private List<HotSaleProduct> fetch(float cursor, int slotSize) {
        String sql = """
                SELECT products.id,
                       products.name,
                       products.quantity,
                       products.price,
                       products.rating_score,
                       products.rating_count,
                       products.selling_count
                FROM products
                WHERE products.sale_score < :lastSaleScore
                ORDER BY products.sale_score DESC
                LIMIT :limit
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("lastSaleScore", cursor)
                .addValue("limit", slotSize);
        return this.jdbcTemplate.query(
                sql,
                params,
                new DataClassRowMapper<>(HotSaleProduct.class)
        );
    }
}
