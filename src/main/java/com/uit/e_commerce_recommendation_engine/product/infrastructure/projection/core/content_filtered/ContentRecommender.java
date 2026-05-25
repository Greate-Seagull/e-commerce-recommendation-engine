package com.uit.e_commerce_recommendation_engine.product.infrastructure.projection.core.content_filtered;

import com.uit.e_commerce_recommendation_engine.product.application.port.Recommender;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.utility.MapstructProductMapper;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.MinimalProduct;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.cursor.iterator.CursorTrackingIterator;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.cursor.iterator.Cursorized;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.cursor.iterator.CursorizedIterator;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.cursor.type.Cursor;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.cursor.type.KeysetCursor;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.cursor.type.ScoreCursor;
import org.jspecify.annotations.NonNull;
import org.springframework.context.annotation.Scope;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@Scope("prototype")
public class ContentRecommender implements Recommender<MinimalProduct> {
    static private final float DEFAULT_SCORE = 0.0f;
    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final MapstructProductMapper mapper;

    public ContentRecommender(NamedParameterJdbcTemplate jdbcTemplate, MapstructProductMapper mapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.mapper = mapper;
    }

    protected Cursor extractCursor(KeysetCursor item) {
        return new ScoreCursor(item.score());
    }

    private List<KeysetCursor> fetch(String accountId, ScoreCursor cursor, int slotSize) {
        // fetch average vector from redis first
        var average = this.getAverageVector(accountId);
        return this.getContentFilteredProducts(average, cursor, slotSize);
    }

    private float[] getAverageVector(String accountId) {
        String sql = """
                SELECT AVG(product_embeddings.embedding) AS avg_embedding
                FROM checkouts
                JOIN bought_items ON bought_items.checkout_id = checkouts.id
                JOIN product_embeddings ON product_embeddings.metadata ->> 'product_id' = bought_items.product_id
                WHERE checkouts.account_id = :accountId;
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("accountId", accountId);
        return this.jdbcTemplate.queryForObject(
                sql,
                params,
                (rs, rowNum) -> {
                    String rawVector = rs.getString(1);
                    if (rawVector == null || rawVector.trim().isEmpty()) {
                        return new float[0];
                    }

                    // Xóa bỏ dấu ngoặc vuông [ và ] ở 2 đầu chuỗi
                    rawVector = rawVector.replace("[", "").replace("]", "");
                    String[] stringNums = rawVector.split(",");

                    float[] result = new float[stringNums.length];
                    for (int i = 0; i < stringNums.length; i++) {
                        result[i] = Float.parseFloat(stringNums[i].trim());
                    }
                    return result;
                }
        );
    }

    private @NonNull List<KeysetCursor> getContentFilteredProducts(float[] avgVector, ScoreCursor cursor, int slotSize) {
        String sql = """
                SELECT products.id,
                       emb.similarity_score AS score
                FROM products
                JOIN (
                    SELECT product_embeddings.metadata->>'product_id' AS product_id,
                           (embedding <=> :avg::vector) AS similarity_score
                    FROM product_embeddings
                    WHERE (embedding <=> :avg::vector) > :lastSimilarityScore
                    ORDER BY similarity_score
                    LIMIT :limit
                ) AS emb ON emb.product_id = products.id
                WHERE products.quantity > 0 OR current_date - products.quantity_submitted_at::date < 7
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("avg", avgVector)
                .addValue("lastSimilarityScore", cursor.score())
                .addValue("limit", slotSize);
        return this.jdbcTemplate.query(
                sql,
                params,
                new DataClassRowMapper<>(KeysetCursor.class)
        );
    }

    @Override
    public CursorTrackingIterator<MinimalProduct> retrieve(Optional<String> accountId, Cursor rawCursor, int size) {
        var cursor = rawCursor instanceof ScoreCursor raw ? raw : this.createDefaultCursor();

        if (accountId.isEmpty()) {
            return CursorizedIterator.empty(cursor);
        }

        return this.createIterator(cursor, this.fetch(accountId.get(), cursor, size));
    }

    private @NonNull ScoreCursor createDefaultCursor() {
        return new ScoreCursor(DEFAULT_SCORE);
    }

    public List<MinimalProduct> retrieve(Optional<String> accountId, int size) {
        return accountId.map(s -> this.fetch(s, this.createDefaultCursor(), size).stream()
                .map(this.mapper::toMinimal)
                .toList()).orElse(Collections.emptyList());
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
}
