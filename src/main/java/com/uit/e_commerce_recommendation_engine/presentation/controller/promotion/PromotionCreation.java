package com.uit.e_commerce_recommendation_engine.presentation.controller.promotion;

import java.time.ZonedDateTime;

public record PromotionCreation(
        float value,
        ZonedDateTime expiry,
        PromotionType type
) {
}
