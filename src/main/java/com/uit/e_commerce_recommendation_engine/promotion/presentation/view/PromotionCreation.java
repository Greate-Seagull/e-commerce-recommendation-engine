package com.uit.e_commerce_recommendation_engine.promotion.presentation.view;

import com.uit.e_commerce_recommendation_engine.promotion.domain.PromotionType;

import java.time.ZonedDateTime;
import java.util.List;

public record PromotionCreation(
        int value,
        PromotionType type,
        ZonedDateTime validFrom,
        ZonedDateTime validTo,
        List<String> applies
) {
}
