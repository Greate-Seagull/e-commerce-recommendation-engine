package com.uit.e_commerce_recommendation_engine.product.application.query.core.random_chosen;

import com.uit.e_commerce_recommendation_engine.product.presentation.view.JpaSummarizedProduct;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.SummarizedProduct;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.Collection;

@Component
public class FallbackService {
    private final NamedParameterJdbcTemplate jdbcTemplate;

    public FallbackService(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Collection<? extends JpaSummarizedProduct> complement(int remaining) {
        String sql = """
                SELECT products.id,
                       products.name,
                       products.quantity,
                       products.price,
                       products.rating_score,
                       products.rating_count,
                       products.selling_count
                FROM products
                TABLESAMPLE SYSTEM (10)
                ORDER BY created_at
                LIMIT :limit
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("limit", remaining);
        return jdbcTemplate.query(
                sql,
                params,
                new DataClassRowMapper<>(SummarizedProduct.class)
        );
    }
}
