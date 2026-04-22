package com.uit.e_commerce_recommendation_engine.presentation.controller.checkout;

import com.uit.e_commerce_recommendation_engine.presentation.controller.product.Product;
import com.uit.e_commerce_recommendation_engine.presentation.controller.promotion.Promotion;

public class RequestedItem {
    private Product product;
    private int quantity;
    private Promotion promotion;

    public int computePrice() {
        int price = product.getPrice();
        if (promotion != null)
            price = promotion.discountPrice(product);
        return price * quantity;
    }

    public String getProductId() {
        return this.product.getId();
    }

    public int getQuantity() {
        return this.quantity;
    }

    public int getBarePrice() {
        return this.product.getPrice();
    }

    public String getPromotionId() {
        if (promotion != null)
            return this.promotion.getId();
        return null;
    }

    public double getDiscountValue() {
        if (promotion != null)
            return this.promotion.getValue();
        return 0.0;
    }
}
