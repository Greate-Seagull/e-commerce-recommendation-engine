package com.uit.e_commerce_recommendation_engine.product.infrastructure.projection;

import com.uit.e_commerce_recommendation_engine.product.infrastructure.persistence.repository.JpaProduct;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.SummarizedProduct;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface JpaProductProjection extends Repository<JpaProduct, String>, JpaSpecificationExecutor<JpaProduct>, QuerydslPredicateExecutor<JpaProduct> {
    @Query(value = """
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
                WHERE products.id IN :ids
            """,
            nativeQuery = true)
    List<SummarizedProduct> getSummarizedIn(@Param("ids") List<String> ids);
}
