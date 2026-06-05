package com.uit.web_server.promotion.presentation.view;

import com.uit.web_server.promotion.domain.PromotionType;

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
