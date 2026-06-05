package com.uit.web_server.promotion.presentation.view;

import com.uit.web_server.promotion.domain.PromotionType;

import java.time.ZonedDateTime;

public record SummarizedPromotion(
        String id,
        float value,
        PromotionType type,
        ZonedDateTime validFrom,
        ZonedDateTime validTo
) {
}
