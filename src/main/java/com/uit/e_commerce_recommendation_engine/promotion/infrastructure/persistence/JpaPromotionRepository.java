package com.uit.e_commerce_recommendation_engine.promotion.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaPromotionRepository extends JpaRepository<JpaPromotion, String> {

}
