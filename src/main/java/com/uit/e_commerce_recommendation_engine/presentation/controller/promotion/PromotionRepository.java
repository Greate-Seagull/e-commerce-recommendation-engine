package com.uit.e_commerce_recommendation_engine.presentation.controller.promotion;

import java.util.List;
import java.util.Optional;

public interface PromotionRepository {
    void save(Promotion promotion);
    Optional<Promotion> getById(String promotionId);
    void apply(String promotion, List<String> products);
}
