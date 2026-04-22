package com.uit.e_commerce_recommendation_engine.presentation.controller.checkout;

public class BoughtItem {
    private final String productId;
    private final int quantity;
    private final int barePrice;
    private final String promotionId;
    private final double discountValue;

    public BoughtItem(
            String productId,
            int quantity,
            int barePrice,
            String promotionId,
            double discountValue
    ) {
        this.productId = productId;
        this.quantity = quantity;
        this.barePrice = barePrice;
        this.promotionId = promotionId;
        this.discountValue = discountValue;
    }
}
