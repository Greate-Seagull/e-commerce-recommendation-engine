package com.uit.e_commerce_recommendation_engine.product.domain;

import java.util.ArrayList;
import java.util.List;

public class Aggregate {
    List<DomainEvent> events = new ArrayList<>();

    public List<DomainEvent> getEvents() {
        return events;
    }

    public void apply(DomainEvent domainEvent) {
        events.add(domainEvent);
    }

    public void clear() {
        events.clear();
    }
}
