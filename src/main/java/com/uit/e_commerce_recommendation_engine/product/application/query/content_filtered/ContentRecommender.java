package com.uit.e_commerce_recommendation_engine.product.application.query.content_filtered;

import com.uit.e_commerce_recommendation_engine.product.application.query.cursor_based.Cursor;
import com.uit.e_commerce_recommendation_engine.product.application.query.cursor_based.CursorTrackingIterator;
import com.uit.e_commerce_recommendation_engine.product.application.query.cursor_based.CompositeCursor;
import com.uit.e_commerce_recommendation_engine.product.application.port.Recommender;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.JpaSummarizedProduct;
import org.jspecify.annotations.NonNull;
import org.springframework.context.annotation.Scope;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.StreamSupport;

@Component
@Scope("prototype")
public class ContentRecommender implements Recommender<JpaSummarizedProduct> {
    private final NamedParameterJdbcTemplate jdbcTemplate;

    private CursorTrackingIterator<ContentFilteredProduct> products;

    public ContentRecommender(NamedParameterJdbcTemplate jdbcTemplate) {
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
        return new Cursor(0.0f);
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
        float last = Float.parseFloat(raw.toString());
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

    private List<ContentFilteredProduct> fetch(String accountId, float cursor, int slotSize) {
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

    private @NonNull List<ContentFilteredProduct> getContentFilteredProducts(float[] avgVector, float cursor, int slotSize) {
        String sql = """
                SELECT products.id,
                       products.name,
                       products.quantity,
                       products.price,
                       products.rating_score,
                       products.rating_count,
                       products.selling_count,
                       emb.similarity_score
                FROM products
                JOIN (
                    SELECT product_embeddings.metadata->>'product_id' AS product_id,
                           (embedding <=> :avg::vector) AS similarity_score
                    FROM product_embeddings
                    WHERE (embedding <=> :avg::vector) > :lastSimilarityScore
                    ORDER BY similarity_score
                    LIMIT :limit
                ) AS emb ON emb.product_id = products.id
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("avg", avgVector)
                .addValue("lastSimilarityScore", cursor)
                .addValue("limit", slotSize);
        return this.jdbcTemplate.query(
                sql,
                params,
                new DataClassRowMapper<>(ContentFilteredProduct.class)
        );
    }
}
