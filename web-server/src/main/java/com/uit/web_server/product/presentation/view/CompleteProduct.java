package com.uit.web_server.product.presentation.view;

public record CompleteProduct(
        String id,
        String name,
        int quantity,
        int price,
        float ratingScore,
        int ratingCount,
        int sellingCount
) {
}
