package com.uit.web_server.checkout.presentation.view;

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
