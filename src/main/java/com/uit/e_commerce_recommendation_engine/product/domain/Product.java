package com.uit.e_commerce_recommendation_engine.product.domain;

import com.uit.e_commerce_recommendation_engine.product.presentation.view.ProductCreation;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.ProductModification;

import java.time.ZonedDateTime;
import java.util.UUID;

public class Product extends Aggregate {
    private String id;
    private String name;
    private int price;
    private int quantity;
    private float ratingScore = 0.0f;
    private int ratingCount = 0;
    private int sellingCount = 0;
    private String accountId;
    private ZonedDateTime createdAt;

    private Product() {
    }

    public Product(String id, String name, int price, int quantity, float ratingScore, int ratingCount, int sellingCount, String accountId, ZonedDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.ratingScore = ratingScore;
        this.ratingCount = ratingCount;
        this.sellingCount = sellingCount;
        this.accountId = accountId;
        this.createdAt = createdAt;
    }

    public static Product create(ProductCreation command, String accountId) {
        Product product = new Product();
        product.id = UUID.randomUUID().toString();
        product.createdAt = ZonedDateTime.now();
        product.accountId = accountId;
        product.setName(command.name());
        product.setPrice(command.price());
        product.setQuantity(command.quantity());

        product.apply(new ProductSubmitted(
                product.id
        ));
        return product;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    private void setName(String name) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Product name must be provided");
        this.name = name;
    }

    public int getPrice() {
        return price;
    }

    private void setPrice(int price) {
        if (price < 0)
            throw new IllegalArgumentException("Price cannot be negative");
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    private void setQuantity(int quantity) {
        if (quantity < 0)
            throw new IllegalArgumentException("Quantity cannot be negative");
        this.quantity = quantity;
    }

    public float getRatingScore() {
        return ratingScore;
    }

    private void setRatingScore(float ratingScore) {
        if (ratingScore < 0 || ratingScore > 5)
            throw new IllegalArgumentException("Rating score must be between 0 and 5");
        this.ratingScore = ratingScore;
    }

    public int getRatingCount() {
        return ratingCount;
    }

    private void setRatingCount(int ratingCount) {
        if (ratingCount < 0)
            throw new IllegalArgumentException("Rating count cannot be negative");
        this.ratingCount = ratingCount;
    }

    public int getSellingCount() {
        return sellingCount;
    }

    public String getAccountId() {
        return accountId;
    }

    public ZonedDateTime getCreatedAt() {
        return createdAt;
    }

    public void update(ProductModification command, String accountId) {
        validateOwnership(accountId);

        if (command.getPrice() != null)
            this.setPrice(command.getPrice());

        if (command.getQuantity() != null)
            this.importQuantity(command.getQuantity());


        float tempRatingScore = this.ratingScore;
        if (command.getRatingScore() != null)
            tempRatingScore = command.getRatingScore();

        int tempRatingCount = this.ratingCount;
        if (command.getRatingCount() != null)
            tempRatingCount = command.getRatingCount();
        this.setRating(tempRatingScore, tempRatingCount);
    }

    private void importQuantity(int quantity) {
        if (quantity < 1)
            throw new IllegalArgumentException("Imported quantity must be greater than 0");
        this.quantity = quantity;
    }

    private void setRating(float tempRatingScore, int tempRatingCount) {
        if (tempRatingScore == 0 && tempRatingCount > 0)
            throw new IllegalArgumentException("Rating score cannot be zero while ratingScore count is present");
        if (tempRatingCount == 0 && tempRatingScore > 0)
            throw new IllegalArgumentException("Rating count cannot be zero while ratingScore score is present");
        this.setRatingScore(tempRatingScore);
        this.setRatingCount(tempRatingCount);
    }

    public boolean isOwnedBy(String accountId) {
        return this.accountId.equals(accountId);
    }

    public boolean isEnough(int quantity) {
        return this.quantity >= quantity;
    }

    public void take(int quantity) {
        if (quantity < 0)
            throw new IllegalArgumentException("Requested quantity cannot be negative");
        if (!this.isEnough(quantity))
            throw new IllegalArgumentException(String.format("Product %s is not enough for %d", this.getId(), quantity));
        this.quantity -= quantity;
        this.sellingCount += quantity;
    }

    public void removeBy(String accountId) {
        validateOwnership(accountId);
        this.apply(new ProductRemoved(
                this.id
        ));
    }

    private void validateOwnership(String accountId) {
        if (!this.isOwnedBy(accountId))
            throw new IllegalArgumentException("Product does not belong to this seller");
    }
}
