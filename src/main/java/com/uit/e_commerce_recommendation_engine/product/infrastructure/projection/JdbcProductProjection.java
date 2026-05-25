package com.uit.e_commerce_recommendation_engine.product.infrastructure.projection;

import com.uit.e_commerce_recommendation_engine.product.application.port.ProductProjection;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.SummarizedProduct;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class JdbcProductProjection implements ProductProjection {
    private final NamedParameterJdbcTemplate jdbcTemplate;

    public JdbcProductProjection(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<SummarizedProduct> getSummarizedIn(List<String> ids) {
        if (ids == null || ids.isEmpty())
            return Collections.emptyList();

        String sql = """
                SELECT products.id,
                       products.name,
                       products.quantity,
                       products.price,
                       products.rating_score,
                       products.rating_count,
                       products.selling_count,
                       CASE
                           WHEN products.price = 0 OR valid_applies.promotion_id IS NULL THEN 0.0
                           WHEN promotions.type = 'FIXED' THEN promotions.value / products.price
                           WHEN promotions.type = 'PERCENTAGE' THEN promotions.value / 100.0
                           ELSE 0.0
                       END::FLOAT4 AS discount_value,
                       CASE
                           WHEN products.price = 0 OR valid_applies.promotion_id IS NULL THEN products.price
                           WHEN promotions.type = 'FIXED' THEN products.price - promotions.value
                           WHEN promotions.type = 'PERCENTAGE' THEN products.price * (100 - promotions.value) / 100.0
                           ELSE products.price
                       END::INT AS discount_price
                FROM products
                LEFT JOIN (
                    SELECT applies.product_id,
                           applies.promotion_id
                    FROM applies
                    WHERE applies.valid_from <= NOW() AND
                          applies.valid_to > NOW()
                ) valid_applies ON valid_applies.product_id = products.id
                LEFT JOIN promotions ON promotions.id = valid_applies.promotion_id
                WHERE products.id IN (:ids)
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("ids", ids);

        return this.jdbcTemplate.query(
                sql,
                params,
                new DataClassRowMapper<>(SummarizedProduct.class)
        );
    }
}
