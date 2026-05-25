package com.uit.e_commerce_recommendation_engine.product.infrastructure.projection.core.collaborative_filtered;

import com.uit.e_commerce_recommendation_engine.product.application.port.Recommender;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.utility.MapstructProductMapper;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.MinimalProduct;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.cursor.iterator.CursorTrackingIterator;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.cursor.iterator.Cursorized;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.cursor.iterator.CursorizedIterator;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.cursor.type.Cursor;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.cursor.type.IdCursor;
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
public class CollaborativeRecommender implements Recommender<MinimalProduct> {
    static private final String DEFAULT_CURSOR = "00000000-0000-0000-0000-000000000000";
    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final MapstructProductMapper mapper;

    public CollaborativeRecommender(NamedParameterJdbcTemplate jdbcTemplate, MapstructProductMapper mapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.mapper = mapper;
    }

    protected Cursor extractCursor(IdCursor supplier) {
        return supplier;
    }

    private List<IdCursor> fetch(String accountId, IdCursor cursor, int slotSize) {
        String sql = """
                SELECT products.id
                FROM products
                JOIN (
                    SELECT recommendations.product_id
                    FROM recommendations
                    WHERE recommendations.account_id = :accountId
                ) AS rec ON rec.product_id = products.id
                WHERE products.id > :lastId AND
                      (products.quantity > 0 OR current_date - products.quantity_submitted_at::date < 7)
                ORDER BY products.id
                LIMIT :limit
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("accountId", accountId)
                .addValue("lastId", cursor.id())
                .addValue("limit", slotSize);
        return this.jdbcTemplate.query(
                sql,
                params,
                new DataClassRowMapper<>(IdCursor.class)
        );
    }

    @Override
    public CursorTrackingIterator<MinimalProduct> retrieve(Optional<String> accountId, Cursor rawCursor, int size) {
        var cursor = rawCursor instanceof IdCursor raw ? raw : this.createDefaultCursor();

        if (accountId.isEmpty()) {
            return CursorizedIterator.empty(cursor);
        }

        return this.createIterator(cursor, this.fetch(accountId.get(), cursor, size));
    }

    private @NonNull IdCursor createDefaultCursor() {
        return new IdCursor(DEFAULT_CURSOR);
    }

    public List<MinimalProduct> retrieve(Optional<String> accountId, int size) {
        if (accountId.isEmpty()) {
            return Collections.emptyList();
        }

        return this.fetch(accountId.get(), this.createDefaultCursor(), size).stream()
                .map(this.mapper::toMinimal)
                .toList();
    }

    private CursorTrackingIterator<MinimalProduct> createIterator(Cursor cursor, List<IdCursor> items) {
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
