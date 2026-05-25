package com.uit.e_commerce_recommendation_engine.promotion.application.port;

import com.uit.e_commerce_recommendation_engine.promotion.domain.Promotion;

import java.util.Optional;

public interface PromotionRepository {
    void save(Promotion promotion);

    Optional<Promotion> getById(String promotionId);

    Optional<Promotion> getById(String promotionId, String accountId);

    void deleteById(String promotionId, String accountId);

    boolean existsByAccountId(String accountId, String promotionId);
}
