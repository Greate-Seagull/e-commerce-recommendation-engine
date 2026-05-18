package com.uit.e_commerce_recommendation_engine.cart.domain;

import com.uit.e_commerce_recommendation_engine.cart.presentation.view.LineItemModification;

public class LineItem {
    private final String productId;
    private int quantity;
    private String promotionId;

    public LineItem(String productId, int quantity, String promotionId) {
        this.productId = productId;
        this.setQuantity(quantity);
        this.setPromotion(promotionId);
    }

    public String getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    private void setQuantity(int quantity) {
        if (quantity < 1)
            throw new IllegalArgumentException("Quantity cannot be less than 1");
        this.quantity = quantity;
    }

    public String getPromotionId() {
        return promotionId;
    }

    public void change(LineItemModification lineitem) {
        if (lineitem.getQuantity() != null)
            this.setQuantity(lineitem.getQuantity());
        if (lineitem.getPromotionId() != null)
            this.setPromotion(lineitem.getPromotionId());
        System.out.println(this.promotionId);
    }

    private void setPromotion(String promotionId) {
        if (promotionId == null || promotionId.isBlank())
            promotionId = null;
        this.promotionId = promotionId;
    }
}
