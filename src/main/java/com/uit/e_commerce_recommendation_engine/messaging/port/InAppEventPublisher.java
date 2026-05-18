package com.uit.e_commerce_recommendation_engine.messaging.port;

import com.uit.e_commerce_recommendation_engine.product.domain.DomainEvent;

import java.util.List;

public interface InAppEventPublisher {
    void publish(DomainEvent event);

    void publish(List<DomainEvent> events);
}
