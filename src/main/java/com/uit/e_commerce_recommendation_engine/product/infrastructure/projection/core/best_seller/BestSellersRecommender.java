package com.uit.e_commerce_recommendation_engine.product.infrastructure.projection.core.best_seller;

import com.uit.e_commerce_recommendation_engine.product.application.port.Recommender;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.utility.MapstructProductMapper;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.MinimalProduct;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.cursor.iterator.CursorTrackingIterator;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.cursor.iterator.Cursorized;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.cursor.iterator.CursorizedIterator;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.cursor.type.Cursor;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.cursor.type.KeysetCursor;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class BestSellersRecommender implements Recommender<MinimalProduct> {
    private static final String DEFAULT_KEY = "00000000-0000-0000-0000-000000000000";
    private static final float DEFAULT_SCORE = Float.MAX_VALUE;
    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final MapstructProductMapper mapper;

    public BestSellersRecommender(NamedParameterJdbcTemplate jdbcTemplate, MapstructProductMapper mapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.mapper = mapper;
    }

    private List<KeysetCursor> fetch(KeysetCursor cursor, int slotSize) {
        String sql = """
                SELECT products.id,
                       products.selling_score AS score
                FROM products
                WHERE (products.selling_score < :lastSellingScore OR (products.selling_score = :lastSellingScore AND products.id > :lastId))
                  AND (products.quantity > 0 OR current_date - products.quantity_submitted_at::date < 7)
                ORDER BY products.selling_score DESC, products.id ASC
                LIMIT :limit
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("lastSellingScore", cursor.score())
                .addValue("limit", slotSize)
                .addValue("lastId", cursor.id());
        return this.jdbcTemplate.query(
                sql,
                params,
                new DataClassRowMapper<>(KeysetCursor.class)
        );
    }

    @Override
    public CursorTrackingIterator<MinimalProduct> retrieve(Optional<String> accountId, Cursor rawCursor, int size) {
        KeysetCursor cursor = rawCursor instanceof KeysetCursor raw ? raw : new KeysetCursor(DEFAULT_KEY, DEFAULT_SCORE);
        return this.createIterator(cursor, this.fetch(cursor, size));
    }

    public List<MinimalProduct> retrieve(Object rawCursor, int size) {
        KeysetCursor cursor = rawCursor instanceof KeysetCursor raw ? raw : new KeysetCursor(DEFAULT_KEY, DEFAULT_SCORE);
        return this.fetch(cursor, size).stream()
                .map(this.mapper::toMinimal)
                .toList();
    }

    private CursorTrackingIterator<MinimalProduct> createIterator(Cursor cursor, List<KeysetCursor> items) {
        return new CursorizedIterator<>(
                items.stream()
                        .map(item -> new Cursorized<>(
                                this.mapper.toMinimal(item),
                                this.extractCursor(item)
                        ))
                        .iterator(),
                cursor
        );
    }

    private KeysetCursor extractCursor(KeysetCursor item) {
        return item;
    }
}
