package com.uit.e_commerce_recommendation_engine.product.infrastructure.persistence.job;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class SellingMaintainer {
    private final NamedParameterJdbcTemplate template;

    @Value("${app.product.selling-decay}")
    private float decay;

    public SellingMaintainer(NamedParameterJdbcTemplate template) {
        this.template = template;
    }

    public void refresh() {
        String sql = """
                UPDATE products
                SET selling_score = products.selling_count * (1 - :decay) / (:decay * (current_date - created_at::date))
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("decay", decay);
        template.update(
                sql,
                params
        );
    }
}
