package com.uit.e_commerce_recommendation_engine.product.infrastructure.projection;

import com.uit.e_commerce_recommendation_engine.product.infrastructure.vector.JpaRecommendation;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.JpaSummarizedProduct;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import java.util.List;

public interface JpaRecommendationProjection extends Repository<JpaRecommendation, String> {

    Page<JpaRecommendationProductId> findProductIdByAccountId(String accountId, Pageable pageable);
}
