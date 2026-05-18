package com.uit.e_commerce_recommendation_engine.product.presentation.view;

public record SummarizedProduct (
        String id,
        String name,
        int quantity,
        int price,
        float ratingScore,
        int ratingCount,
        int sellingCount
) implements JpaSummarizedProduct {
    @Override
    public String getId() {
        return this.id;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public int getQuantity() {
        return this.quantity;
    }

    @Override
    public int getPrice() {
        return this.price;
    }

    @Override
    public float getRatingScore() {
        return this.ratingScore;
    }

    @Override
    public int getRatingCount() {
        return this.ratingCount;
    }

    @Override
    public int getSellingCount() {
        return this.sellingCount;
    }
}

//public class SummarizedProduct implements JpaSummarizedProduct {
//    private String id;
//    private String name;
//    private int quantity;
//    private int price;
//    private float ratingScore;
//    private int ratingCount;
//    private int sellingCount;
//
//    public SummarizedProduct() {
//    }
//
//    public void setId(String id) {
//        this.id = id;
//    }
//
//    public void setName(String name) {
//        this.name = name;
//    }
//
//    public void setQuantity(int quantity) {
//        this.quantity = quantity;
//    }
//
//    public void setPrice(int price) {
//        this.price = price;
//    }
//
//    public void setRatingScore(float ratingScore) {
//        this.ratingScore = ratingScore;
//    }
//
//    public void setRatingCount(int ratingCount) {
//        this.ratingCount = ratingCount;
//    }
//
//    public void setSellingCount(int sellingCount) {
//        this.sellingCount = sellingCount;
//    }
//
//    @Override
//    public String getId() {
//        return this.id;
//    }
//
//    @Override
//    public String getName() {
//        return this.name;
//    }
//
//    @Override
//    public int getQuantity() {
//        return this.quantity;
//    }
//
//    @Override
//    public int getPrice() {
//        return this.price;
//    }
//
//    @Override
//    public float getRatingScore() {
//        return this.ratingScore;
//    }
//
//    @Override
//    public int getRatingCount() {
//        return this.ratingCount;
//    }
//
//    @Override
//    public int getSellingCount() {
//        return this.sellingCount;
//    }
//}