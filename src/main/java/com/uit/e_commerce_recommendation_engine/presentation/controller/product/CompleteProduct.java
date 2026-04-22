package com.uit.e_commerce_recommendation_engine.presentation.controller.product;

public record CompleteProduct(
        String id,
        String name,
        int quantity,
        int price,
        float ratingScore,
        int ratingCount,
        int sellingCount,
        String accountId
) {
}
