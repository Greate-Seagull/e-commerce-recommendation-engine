package com.uit.e_commerce_recommendation_engine.product.domain;

import java.time.Instant;

public class DomainEvent {
    private final String id;
    private final Instant timestamp;

    public DomainEvent(String id) {
        this.id = id;
        this.timestamp = Instant.now();
    }

    public String getId() {
        return id;
    }
}
