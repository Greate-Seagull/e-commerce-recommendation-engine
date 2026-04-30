package com.uit.e_commerce_recommendation_engine.product.domain;

public class ProductSubmitted extends DomainEvent {
    public ProductSubmitted(String id) {
        super(id);
    }
}
