package com.uit.e_commerce_recommendation_engine.cart;

public record LineItemModificationResponse(
        String productId,
        int quantity,
        String promotionId
) {
}
