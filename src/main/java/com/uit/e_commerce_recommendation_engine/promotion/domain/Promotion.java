package com.uit.e_commerce_recommendation_engine.promotion.domain;

import com.uit.e_commerce_recommendation_engine.product.domain.Product;
import com.uit.e_commerce_recommendation_engine.promotion.presentation.view.PromotionCreation;
import com.uit.e_commerce_recommendation_engine.promotion.presentation.view.PromotionModification;
import com.uit.e_commerce_recommendation_engine.web.AppException;
import org.jspecify.annotations.NonNull;

import java.time.ZonedDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class Promotion {
    private String id;
    private String accountId;
    private int value;
    private PromotionType type;
    private ZonedDateTime validFrom;
    private ZonedDateTime validTo;
    private Set<String> products = new HashSet<>();

    private Promotion() {
    }

    public Promotion(String id, String accountId, int value, PromotionType type, ZonedDateTime validFrom, ZonedDateTime validTo, Set<String> products) {
        this.id = id;
        this.accountId = accountId;
        this.value = value;
        this.type = type;
        this.validFrom = validFrom;
        this.validTo = validTo;
        this.products = products;
    }

    public static Promotion create(PromotionCreation request, String accountId) {
        Promotion promotion = new Promotion();
        promotion.id = UUID.randomUUID().toString();
        promotion.accountId = accountId;
        promotion.setDiscount(request.value(), request.type());
        promotion.setValidTime(request.validFrom(), request.validTo());
        promotion.setAppliedProducts(request.applies());
        return promotion;
    }

    public String getId() {
        return id;
    }

    public String getAccountId() {
        return accountId;
    }

    public int getValue() {
        return value;
    }

    public PromotionType getType() {
        return type;
    }

    public ZonedDateTime getValidFrom() {
        return validFrom;
    }

    public ZonedDateTime getValidTo() {
        return validTo;
    }

    private void setValidTime(ZonedDateTime validFrom, ZonedDateTime validTo) {
        if (validFrom == null)
            throw new AppException("Promotion valid from must be provided");
        if (!this.isEven(validFrom))
            throw new AppException("Promotion valid from must be even");
        if (validTo == null)
            throw new AppException("Promotion valid to must be provided");
        if (!this.isEven(validTo))
            throw new AppException("Promotion valid to must be even");

        if (validFrom.isBefore(ZonedDateTime.now()))
            throw new AppException("Promotion valid from must be start from");
        if (validFrom.plusHours(1).isAfter(validTo))
            throw new AppException("Promotion valid from must be before valid to at least one hour");

        this.validFrom = validFrom;
        this.validTo = validTo;
    }

    private boolean isEven(@NonNull ZonedDateTime period) {
        int minute = period.getMinute();
        int second = period.getSecond();
        return minute % 30 == 0 && second == 0;
    }

    public Set<String> getProducts() {
        return products;
    }

    private void setDiscount(int value, PromotionType type) {
        switch (type) {
            case FIXED:
                this.setFixedValue(value);
                break;
            case PERCENTAGE:
                this.setPercentageValue(value);
                break;
            default:
                throw new AppException("Invalid promotion type");
        }
        this.type = type;
    }

    private void setPercentageValue(int value) {
        if (value <= 0 || value > 100)
            throw new AppException("Promotion value for percentage type must be between 1 and 100");
        this.value = value;
    }

    private void setFixedValue(int value) {
        if (value < 1)
            throw new AppException("Promotion value for fixed type must be greater than or equal to 1");
        this.value = value;
    }

    private void setAppliedProducts(List<String> applies) {
        if (applies == null || applies.isEmpty())
            return;

        this.products.addAll(applies);
    }

    public boolean isOwnedBy(String accountId) {
        return this.accountId.equals(accountId);
    }

    public int discountPrice(Product product) {
        if (this.isExpired())
            throw new AppException(String.format("Promotion %s has expired", this.getId()));
        if (!this.canBeAppliedTo(product.getId()))
            throw new AppException(String.format("Promotion %s cannot be applied to product %s", this.getId(), product.getId()));
        return switch (this.type) {
            case FIXED -> Math.max(0, product.getPrice() - value);
            case PERCENTAGE -> product.getPrice() / 100 * (100 - value);
        };
    }

    public boolean canBeAppliedTo(String product) {
        return this.products.contains(product);
    }

    private boolean isExpired() {
        return this.validTo.isBefore(ZonedDateTime.now());
    }

    public void apply(List<Product> products, String accountId) {
        if (!this.isOwnedBy(accountId))
            throw new AppException("Promotion is owned by another account");

        for (Product product : products) {
            if (!product.isOwnedBy(accountId))
                throw new AppException("Product is owned by another account");
        }

        for (Product product : products)
            this.products.add(product.getId());
    }

    public void update(PromotionModification modification) {
        if (this.didStart())
            throw new AppException("Promotion cannot be updated after started");
        if (modification.getValue() != null)
            this.setDiscount(modification.getValue(), this.type);
        if (modification.getApplies() != null)
            this.setAppliedProducts(modification.getApplies());
    }

    private boolean didStart() {
        return this.validFrom.isBefore(ZonedDateTime.now());
    }

    public void canBeRemoved() {
        if (this.didStart())
            throw new AppException("Promotion cannot be removed after started");
    }
}
