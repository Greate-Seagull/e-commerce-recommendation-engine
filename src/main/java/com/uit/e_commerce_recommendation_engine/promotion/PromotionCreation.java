package com.uit.e_commerce_recommendation_engine.promotion;

import java.time.ZonedDateTime;

public record PromotionCreation(
        float value,
        ZonedDateTime expiry,
        PromotionType type
) {
}
