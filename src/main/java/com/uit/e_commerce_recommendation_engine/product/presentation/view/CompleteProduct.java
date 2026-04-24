package com.uit.e_commerce_recommendation_engine.product.presentation.view;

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
