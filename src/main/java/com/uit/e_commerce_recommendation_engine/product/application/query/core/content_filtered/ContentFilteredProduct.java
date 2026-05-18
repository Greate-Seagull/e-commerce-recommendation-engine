package com.uit.e_commerce_recommendation_engine.product.application.query.core.content_filtered;

import com.uit.e_commerce_recommendation_engine.product.application.query.core.CursoredSummarizedProduct;

public class ContentFilteredProduct implements CursoredSummarizedProduct {
    private float similarityScore;
    private String id;
    private String name;
    private int quantity;
    private int price;
    private float ratingScore;
    private int ratingCount;
    private int sellingCount;

    public void setSimilarityScore(float similarityScore) {
        this.similarityScore = similarityScore;
    }

    @Override
    public Float getCursor() {
        return this.similarityScore;
    }

    @Override
    public String getId() {
        return this.id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @Override
    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public int getQuantity() {
        return this.quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    @Override
    public int getPrice() {
        return this.price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    @Override
    public float getRatingScore() {
        return this.ratingScore;
    }

    public void setRatingScore(float ratingScore) {
        this.ratingScore = ratingScore;
    }

    @Override
    public int getRatingCount() {
        return this.ratingCount;
    }

    public void setRatingCount(int ratingCount) {
        this.ratingCount = ratingCount;
    }

    @Override
    public int getSellingCount() {
        return this.sellingCount;
    }

    public void setSellingCount(int sellingCount) {
        this.sellingCount = sellingCount;
    }
}
