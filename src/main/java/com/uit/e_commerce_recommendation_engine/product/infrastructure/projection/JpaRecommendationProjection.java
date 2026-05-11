package com.uit.e_commerce_recommendation_engine.product.infrastructure.projection;

import com.uit.e_commerce_recommendation_engine.product.infrastructure.vector.JpaRecommendation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

public interface JpaRecommendationProjection extends Repository<JpaRecommendation, String> {

    Page<JpaRecommendation> findByAccountId(String accountId, Pageable pageable);
}
