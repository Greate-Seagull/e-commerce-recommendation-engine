package com.uit.e_commerce_recommendation_engine.checkout.domain;

public record BoughtItem(
        String productId,
        int quantity,
        int barePrice,
        String promotionId,
        double discountValue,
        int total
) {
}
