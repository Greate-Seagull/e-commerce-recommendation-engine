package com.uit.e_commerce_recommendation_engine.presentation.controller.cart;

public record LineItemModificationResponse(
        String productId,
        int quantity,
        String promotionId
) {
}
