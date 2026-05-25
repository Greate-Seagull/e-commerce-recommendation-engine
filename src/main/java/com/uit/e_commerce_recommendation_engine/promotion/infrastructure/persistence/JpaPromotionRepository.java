package com.uit.e_commerce_recommendation_engine.promotion.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JpaPromotionRepository extends JpaRepository<JpaPromotion, String> {

    Optional<JpaPromotion> findByIdAndAccountId(String promotionId, String accountId);

    void deleteByIdAndAccountId(String promotionId, String accountId);

    boolean existsByIdAndAccountId(String promotionId, String accountId);
}
