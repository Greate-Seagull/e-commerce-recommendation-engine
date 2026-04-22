package com.uit.e_commerce_recommendation_engine.presentation.controller.cart;

import java.util.Optional;

public class LineItemModificationRequest {
    private String productId;
    private Optional<Integer> quantity;
    private Optional<String> promotionId;

    public String getProductId() {
        return productId;
    }

    public Optional<Integer> getQuantity() {
        return quantity;
    }

    public Optional<String> getPromotionId() {
        return promotionId;
    }
}
