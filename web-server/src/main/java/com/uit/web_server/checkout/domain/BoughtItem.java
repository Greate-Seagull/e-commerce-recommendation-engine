package com.uit.web_server.checkout.domain;

public record BoughtItem(
        String productId,
        int quantity,
        int barePrice,
        String promotionId,
        int discountValue,
        int total
) {
}
