package com.uit.web_server.promotion.presentation.view;

import com.uit.web_server.promotion.domain.PromotionType;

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
