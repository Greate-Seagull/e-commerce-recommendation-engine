package com.uit.e_commerce_recommendation_engine.promotion.presentation.view;

import com.uit.e_commerce_recommendation_engine.promotion.domain.PromotionType;

import java.time.ZonedDateTime;
import java.util.Set;

public record CompletePromotion(
        String id,
        float value,
        PromotionType type,
        ZonedDateTime validFrom,
        ZonedDateTime validTo,
        Set<String> products
) {
}
