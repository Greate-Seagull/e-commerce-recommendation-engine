package com.uit.e_commerce_recommendation_engine.presentation.controller.product;

import java.util.UUID;

public class Product {
    private String id;
    private String name;
    private int price;
    private int quantity;
    private float ratingScore = 0.0f;
    private int ratingCount = 0;
    private int sellingCount = 0;
    private String accountId;

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public float getRatingScore() {
        return ratingScore;
    }

    public int getRatingCount() {
        return ratingCount;
    }

    public int getSellingCount() {
        return sellingCount;
    }

    public String getAccountId() {
        return accountId;
    }

    public static Product create(ProductCreation command, String accountId) {
        Product product = new Product();
        product.id = UUID.randomUUID().toString();
        product.accountId = accountId;
        product.setName(command.name());
        product.setPrice(command.price());
        product.setQuantity(command.quantity());
        return product;
    }

    private void setQuantity(int quantity) {
        if (quantity < 1)
            throw new IllegalArgumentException("Quantity must be greater than 0");
        this.quantity = quantity;
    }

    private void setPrice(int price) {
        if(price < 0)
            throw new IllegalArgumentException("Price cannot be negative");
        this.price = price;
    }

    private void setName(String name) {
        if(name == null || name.isBlank())
            throw new IllegalArgumentException("Product name must be provided");
        this.name = name;
    }

    public void update(ProductModification command) {
        if(command.getPrice() != null)
            this.setPrice(command.getPrice()
                    .orElseThrow(() -> new IllegalArgumentException("Price cannot be null"))
            );

        if (command.getQuantity() != null)
            this.setQuantity(command.getQuantity()
                    .orElseThrow(() -> new IllegalArgumentException("Quantity cannot be null"))
            );


        float tempRatingScore = this.ratingScore;
        if (command.getRatingScore() != null)
            tempRatingScore = command.getRatingScore()
                    .orElseThrow(() -> new IllegalArgumentException("Rating score cannot be null"));

        int tempRatingCount = this.ratingCount;
        if (command.getRatingCount() != null)
            tempRatingCount = command.getRatingCount()
                    .orElseThrow(() -> new IllegalArgumentException("Rating count cannot be null"));
        this.setRating(tempRatingScore, tempRatingCount);
    }

    private void setRating(float tempRatingScore, int tempRatingCount) {
        if (tempRatingScore == 0 && tempRatingCount > 0)
            throw new IllegalArgumentException("Rating score cannot be zero while ratingScore count is present");
        if (tempRatingCount == 0 && tempRatingScore > 0)
            throw new IllegalArgumentException("Rating count cannot be zero while ratingScore score is present");
        this.setRatingScore(tempRatingScore);
        this.setRatingCount(tempRatingCount);
    }

    private void setRatingCount(int ratingCount) {
        if (ratingCount < 0)
            throw new IllegalArgumentException("Rating count cannot be negative");
        this.ratingCount = ratingCount;
    }

    private void setRatingScore(float ratingScore) {
        if (ratingScore < 0 || ratingScore > 5)
            throw new IllegalArgumentException("Rating score must be between 0 and 5");
        this.ratingScore = ratingScore;
    }

    public boolean isOwnedBy(String accountId) {
        return this.accountId.equals(accountId);
    }

    public boolean isEnough(int quantity) {
        return this.quantity >= quantity;
    }
}
