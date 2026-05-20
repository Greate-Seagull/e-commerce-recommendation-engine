package com.uit.e_commerce_recommendation_engine.promotion.infrastructure.projection;

import com.uit.e_commerce_recommendation_engine.promotion.infrastructure.persistence.JpaPromotion;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.Repository;

public interface JpaPromotionProjection extends Repository<JpaPromotion, String>, JpaSpecificationExecutor<JpaPromotion>, QuerydslPredicateExecutor<JpaPromotion> {
}
