package com.uit.e_commerce_recommendation_engine.product.domain;

public class ProductRemoved extends DomainEvent {
    public ProductRemoved(String id) {
        super(id);
    }
}
