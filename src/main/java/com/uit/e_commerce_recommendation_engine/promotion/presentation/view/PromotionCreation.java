package com.uit.e_commerce_recommendation_engine.promotion.presentation.view;

import com.uit.e_commerce_recommendation_engine.promotion.domain.PromotionType;

import java.time.ZonedDateTime;

public record PromotionCreation(
        float value,
        ZonedDateTime expiry,
        PromotionType type
) {
}
