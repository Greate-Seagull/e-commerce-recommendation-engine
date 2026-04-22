package com.uit.e_commerce_recommendation_engine.presentation.controller.cart;

public class Lineitem{
    private String productId;
    private int quantity;
    private String promotionId;

    public String getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getPromotionId() {
        return promotionId;
    }

    public Lineitem(String productId, int quantity, String promotionId) {
        this.productId = productId;
        this.quantity = quantity;
        this.promotionId = promotionId;
    }

    public void change(LineItemModificationRequest lineitem) {
        if (lineitem.getQuantity() != null)
            this.quantity = lineitem.getQuantity()
                    .orElseThrow(() -> new IllegalArgumentException("Line item quantity cannot be null"));
        if (lineitem.getPromotionId() != null)
            this.promotionId = lineitem.getPromotionId().orElse(null);
    }
}
