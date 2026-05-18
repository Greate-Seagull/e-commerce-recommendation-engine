package com.uit.e_commerce_recommendation_engine.checkout.presentation.view;

public record SummarizedBoughtItem(
        int id,
        String checkoutId,
        String productId,
        String productName,
        int quantity,
        int barePrice,
        int discountValue
) {
}
