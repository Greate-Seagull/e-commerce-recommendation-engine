package com.uit.e_commerce_recommendation_engine.presentation.controller.promotion;

import java.time.ZonedDateTime;
import java.util.UUID;

public class Promotion {
    private String id;
    private String accountId;
    private float value;
    private ZonedDateTime expiry;

    public static Promotion create(PromotionCreation request, String accountId) {
        Promotion promotion = new Promotion();
        promotion.id = UUID.randomUUID().toString();
        promotion.accountId = accountId;
        promotion.setDiscount(request.value(), request.type());
        promotion.setExpiry(request.expiry());
        return promotion;
    }

    private void setExpiry(ZonedDateTime expiry) {
        if (expiry == null)
            throw new IllegalArgumentException("Promotion expiry cannot be null");
        if (expiry.isBefore(ZonedDateTime.now()))
            throw new IllegalArgumentException("Promotion expiry cannot be before current date");
        this.expiry = expiry;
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
}
