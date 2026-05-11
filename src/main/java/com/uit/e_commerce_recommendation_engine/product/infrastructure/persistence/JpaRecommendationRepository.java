package com.uit.e_commerce_recommendation_engine.product.infrastructure.persistence;

import com.uit.e_commerce_recommendation_engine.product.infrastructure.vector.JpaRecommendation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaRecommendationRepository extends JpaRepository<JpaRecommendation, String> {
}
