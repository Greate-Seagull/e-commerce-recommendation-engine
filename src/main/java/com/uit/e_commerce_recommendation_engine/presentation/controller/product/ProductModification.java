package com.uit.e_commerce_recommendation_engine.presentation.controller.product;

import java.util.Optional;

public class ProductModification
{
    private Optional<Integer> price;
    private Optional<Integer> quantity;
    private Optional<Float> ratingScore;
    private Optional<Integer> ratingCount;

    public Optional<Integer> getPrice() {
        return price;
    }

    public Optional<Integer> getQuantity() {
        return quantity;
    }

    public Optional<Float> getRatingScore() {
        return ratingScore;
    }

    public Optional<Integer> getRatingCount() {
        return ratingCount;
    }
}
