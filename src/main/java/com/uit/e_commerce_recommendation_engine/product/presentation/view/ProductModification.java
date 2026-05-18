package com.uit.e_commerce_recommendation_engine.product.presentation.view;

import lombok.Getter;

@Getter
public class ProductModification {
    private Integer price;
    private Integer quantity;
    private Float ratingScore;
    private Integer ratingCount;

    public void setPrice(Integer price) {
        if (price == null)
            price = 0;
        this.price = price;
    }

    public void setQuantity(Integer quantity) {
        if (quantity == null)
            quantity = 1;
        this.quantity = quantity;
    }

    public void setRatingScore(Float ratingScore) {
        if (ratingScore == null)
            ratingScore = 0.0f;
        this.ratingScore = ratingScore;
    }

    public void setRatingCount(Integer ratingCount) {
        if (ratingCount == null)
            ratingCount = 0;
        this.ratingCount = ratingCount;
    }
}
