package com.uit.e_commerce_recommendation_engine.product.presentation.view;

public record SummarizedProduct(
        String id,
        String name,
        int quantity,
        int price,
        float ratingScore,
        int ratingCount,
        int sellingCount,
        float discountValue,
        int discountPrice
) {
}