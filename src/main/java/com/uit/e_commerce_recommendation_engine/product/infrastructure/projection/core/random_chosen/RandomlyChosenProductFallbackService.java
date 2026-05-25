package com.uit.e_commerce_recommendation_engine.product.infrastructure.projection.core.random_chosen;

import com.uit.e_commerce_recommendation_engine.product.application.port.FallbackService;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.MinimalProduct;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.Collection;

@Component
public class RandomlyChosenProductFallbackService implements FallbackService<MinimalProduct> {
    private final NamedParameterJdbcTemplate jdbcTemplate;

    public RandomlyChosenProductFallbackService(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Collection<MinimalProduct> complement(int size) {
        String sql = """
                SELECT products.id,
                       products.created_at
                FROM products
                TABLESAMPLE SYSTEM (10)
                WHERE products.quantity > 0 OR current_date - products.quantity_submitted_at::date < 7
                ORDER BY created_at DESC
                LIMIT :limit
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("limit", size);
        return jdbcTemplate.query(
                sql,
                params,
                new DataClassRowMapper<>(MinimalProduct.class)
        );
    }
}
