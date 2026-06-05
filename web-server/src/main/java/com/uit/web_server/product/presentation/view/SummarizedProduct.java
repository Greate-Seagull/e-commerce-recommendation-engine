package com.uit.web_server.product.presentation.view;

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