package com.uit.e_commerce_recommendation_engine.promotion.presentation.view;

import com.uit.e_commerce_recommendation_engine.promotion.domain.PromotionType;

import java.time.ZonedDateTime;

public record PromotionQuery(
        String id,

        Integer fromValue,
        Integer toValue,

        ZonedDateTime fromExpiry,
        ZonedDateTime toExpiry,

        PromotionType type
) {
}
