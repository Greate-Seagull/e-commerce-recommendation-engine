package com.uit.e_commerce_recommendation_engine.checkout;

public record CompleteBoughtItem(
        String productId,
        String quantity,
        int barePrice,
        String promotionId,
        double value
) {
}
