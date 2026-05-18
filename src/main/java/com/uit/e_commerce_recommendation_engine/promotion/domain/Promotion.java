package com.uit.e_commerce_recommendation_engine.promotion.domain;

import com.uit.e_commerce_recommendation_engine.product.domain.Product;
import com.uit.e_commerce_recommendation_engine.promotion.presentation.view.PromotionCreation;

import java.time.ZonedDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class Promotion {
    private String id;
    private String accountId;
    private float value;
    private PromotionType type;
    private ZonedDateTime expiry;
    private Set<String> products = new HashSet<>();

    private Promotion() {
    }

    public Promotion(String id, String accountId, float value, PromotionType type, ZonedDateTime expiry, Set<String> products) {
        this.id = id;
        this.accountId = accountId;
        this.value = value;
        this.type = type;
        this.expiry = expiry;
        this.products = products;
    }

    public static Promotion create(PromotionCreation request, String accountId) {
        Promotion promotion = new Promotion();
        promotion.id = UUID.randomUUID().toString();
        promotion.accountId = accountId;
        promotion.setDiscount(request.value(), request.type());
        promotion.setExpiry(request.expiry());
        return promotion;
    }

    public String getId() {
        return id;
    }

    public String getAccountId() {
        return accountId;
    }

    public float getValue() {
        return value;
    }

    public PromotionType getType() {
        return type;
    }

    public ZonedDateTime getExpiry() {
        return expiry;
    }

    private void setExpiry(ZonedDateTime expiry) {
        if (expiry == null)
            throw new IllegalArgumentException("Promotion expiry cannot be null");
        if (expiry.isBefore(ZonedDateTime.now()))
            throw new IllegalArgumentException("Promotion expiry cannot be before current date");
        this.expiry = expiry;
    }

    public Set<String> getProducts() {
        return products;
    }

    private void setDiscount(float value, PromotionType type) {
        switch (type) {
            case FIXED:
                this.setFixedValue(value);
                break;
            case PERCENTAGE:
                this.setPercentageValue(value);
                break;
            default:
                throw new IllegalArgumentException("Invalid promotion type");
        }
        this.type = type;
    }

    private void setPercentageValue(float value) {
        if (value <= 0 || value > 1)
            throw new IllegalArgumentException("Promotion value for percentage type must be greater than 0 and less than or equal to 1");
        this.value = value;
    }

    private void setFixedValue(float value) {
        if (value < 1)
            throw new IllegalArgumentException("Promotion value for fixed type must be greater than or equal to 1");
        this.value = value;
    }

    public boolean isOwnedBy(String accountId) {
        return this.accountId.equals(accountId);
    }

    public int discountPrice(Product product) {
        if (this.isExpired())
            throw new IllegalArgumentException(String.format("Promotion %s has expired", this.getId()));
        if (!this.canBeAppliedTo(product.getId()))
            throw new IllegalArgumentException(String.format("Promotion %s cannot be applied to product %s", this.getId(), product.getId()));
        return switch (this.type) {
            case FIXED -> (int) Math.max(0, product.getPrice() - value);
            case PERCENTAGE -> (int) (product.getPrice() * (1.0 - value));
            default -> throw new IllegalArgumentException("Invalid promotion type");
        };
    }

    public boolean canBeAppliedTo(String product) {
        return this.products.contains(product);
    }

    private boolean isExpired() {
        return this.expiry.isBefore(ZonedDateTime.now());
    }

    public void apply(List<Product> products, String accountId) {
        if (!this.isOwnedBy(accountId))
            throw new IllegalArgumentException("Promotion is owned by another account");

        for (Product product : products) {
            if (!product.isOwnedBy(accountId))
                throw new IllegalArgumentException("Product is owned by another account");
        }

        for (Product product : products)
            this.products.add(product.getId());
    }
}
