package com.uit.e_commerce_recommendation_engine.checkout.presentation.view;

public record CompleteBoughtItem(
        String productId,
        String quantity,
        int barePrice,
        String promotionId,
        double discountValue
) {
}
