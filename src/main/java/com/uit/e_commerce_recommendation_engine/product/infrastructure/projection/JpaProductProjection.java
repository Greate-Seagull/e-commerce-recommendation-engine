package com.uit.e_commerce_recommendation_engine.product.infrastructure.projection;

import com.uit.e_commerce_recommendation_engine.product.infrastructure.persistence.JpaProduct;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.BestSellingProduct;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.HotSaleProduct;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.JpaSummarizedProduct;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface JpaProductProjection extends Repository<JpaProduct, String> {

    @Query(value = "SELECT *, " +
            "selling_count * POWER(:decay, EXTRACT( DAY FROM (NOW() - created_at))) AS score " +
            "FROM products " +
            "ORDER BY score DESC",
            nativeQuery = true)
    Page<BestSellingProduct> findBestSellers(@Param("decay") double decay, Pageable pageable);

    @Query(value = """
        SELECT 
            p.id,
            p.name,
            p.quantity,
            p.price,
            p.rating_score,
            p.rating_count,
            p.selling_count,
            (
                -- Discount Score Logic
                (CASE 
                    WHEN pr.type = 'FIXED' AND (p.price + pr.value) > 0 
                        THEN (pr.value / (p.price + pr.value))
                    WHEN pr.type = 'PERCENTAGE' 
                        THEN pr.value
                    ELSE 0 
                 END * :discountWeight) 
                + 
                -- Urgency Score Logic (1 - (hours_passed / 168))
                ((
                    1 - (EXTRACT(EPOCH FROM (pr.expiry - NOW())) / 3600 / 168)
                ) * :urgencyWeight)
            ) AS score
        FROM products p 
        JOIN applies a ON a.product_id = p.id 
        JOIN promotions pr ON pr.id = a.promotion_id
        WHERE pr.expiry BETWEEN NOW() AND NOW() + INTERVAL '7 days'
        ORDER BY score DESC
                """,
            nativeQuery = true)
    Page<HotSaleProduct> findHotSales(@Param("discountWeight") int discountWeight, @Param("urgencyWeight") int urgencyWeight, Pageable pageable);

    Page<JpaSummarizedProduct> getManySummarizedByIdIn(List<String> productIds, Pageable pageable);

    @Query(value = "SELECT id, name, quantity, price, rating_score, rating_count, selling_count " +
            "FROM products " +
            "WHERE id NOT IN :excluded " +
            "ORDER BY RANDOM()",
        nativeQuery = true)
    Page<JpaSummarizedProduct> getManyRandomSummarizedByExcluding(@Param("excluded") List<String> excluded, PageRequest remainingPageable);

    @Query(
            value = """
                    SELECT 
                        products.id, 
                        products.name,
                        products.quantity,
                        products.price,
                        products.rating_score,
                        products.rating_count,
                        products.selling_count
                    FROM recommendations
                    JOIN products ON products.id = recommendations.product_id
                    WHERE recommendations.account_id = :accountId
                    """,
            nativeQuery = true
    )
    Page<JpaSummarizedProduct> findBiasHistory(@Param("accountId") String accountId, Pageable pageable);
}
