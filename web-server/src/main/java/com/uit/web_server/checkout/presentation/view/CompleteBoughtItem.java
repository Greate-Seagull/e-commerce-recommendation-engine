package com.uit.web_server.checkout.presentation.view;

public record CompleteBoughtItem(
        String productId,
        String quantity,
        int barePrice,
        String promotionId,
        double discountValue
) {
}
