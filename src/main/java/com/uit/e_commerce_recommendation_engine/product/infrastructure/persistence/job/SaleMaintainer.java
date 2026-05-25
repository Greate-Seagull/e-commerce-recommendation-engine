package com.uit.e_commerce_recommendation_engine.product.infrastructure.persistence.job;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class SaleMaintainer {
    private final NamedParameterJdbcTemplate paramTemplate;
    private final JdbcTemplate jdbcTemplate;
    @Value("${app.product.sale-discount-weight}")
    private int discountWeight;
    @Value("${app.product.sale-urgency-weight}")
    private int urgencyWeight;

    public SaleMaintainer(NamedParameterJdbcTemplate paramTemplate, JdbcTemplate jdbcTemplate) {
        this.paramTemplate = paramTemplate;
        this.jdbcTemplate = jdbcTemplate;
    }

    public void refresh() {
        this.refreshLatestApplies();
        this.refreshSaleFactors();
        this.updateSaleScores();
    }

    public void refreshLatestApplies() {
        String sql = """
                REFRESH MATERIALIZED VIEW latest_applies
                """;
        this.jdbcTemplate.update(sql);
    }

    public void refreshSaleFactors() {
        String sql = """
                REFRESH MATERIALIZED VIEW product_sale_factors
                """;
        this.jdbcTemplate.update(sql);
    }

    public void updateSaleScores() {
        updateSaleScores(this.discountWeight, this.urgencyWeight);
    }

    private void updateSaleScores(int discountWeight, int urgencyWeight) {
        String sql = """
                UPDATE products
                SET sale_score = 1.0 * product_sale_factors.promotion_value * :discountWeight
                                + 1.0 * product_sale_factors.promotion_urgency * :urgencyWeight
                FROM product_sale_factors
                WHERE id = product_sale_factors.product_id
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("discountWeight", discountWeight)
                .addValue("urgencyWeight", urgencyWeight);
        this.paramTemplate.update(
                sql,
                params
        );
    }
}
