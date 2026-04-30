package com.uit.e_commerce_recommendation_engine.messaging.adapter;

import com.uit.e_commerce_recommendation_engine.messaging.port.InAppEventPublisher;
import com.uit.e_commerce_recommendation_engine.product.domain.DomainEvent;
import com.uit.e_commerce_recommendation_engine.product.domain.ProductRemoved;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SpringInAppEventPublisher implements InAppEventPublisher {
    private final ApplicationEventPublisher publisher;

    public SpringInAppEventPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    @Override
    public void publish(List<DomainEvent> events) {
        events.forEach(this::publish);
    }

    @Override
    public void publish(DomainEvent domainEvent) {
        this.publisher.publishEvent(domainEvent);
    }
}
