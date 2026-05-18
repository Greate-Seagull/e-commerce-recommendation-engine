package com.uit.e_commerce_recommendation_engine.checkout.domain;

import com.uit.e_commerce_recommendation_engine.product.domain.Product;
import com.uit.e_commerce_recommendation_engine.promotion.domain.Promotion;

public class RequestedItem {
    private final Product product;
    private final int quantity;
    private final Promotion promotion;

    public RequestedItem(Product product, int quantity, Promotion promotion) {
        this.product = product;
        this.quantity = quantity;
        this.promotion = promotion;
    }

    public Product getProduct() {
        return this.product;
    }

    public int computePrice() {
        int price = product.getPrice();
        if (promotion != null)
            price = promotion.discountPrice(product);
        return price * quantity;
    }

    public void checkout() {
        this.product.take(this.quantity);
    }

    public BoughtItem print() {
        String promotionId = null;
        float discountValue = 0;
        if (promotion != null) {
            promotionId = promotion.getId();
            discountValue = promotion.getValue();
        }

        return new BoughtItem(
                product.getId(),
                this.quantity,
                product.getPrice(),
                promotionId,
                discountValue,
                this.computePrice()
        );
    }
}
