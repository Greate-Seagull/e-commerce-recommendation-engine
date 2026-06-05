package com.uit.web_server.messaging.adapter;

import com.uit.web_server.messaging.port.InAppEventPublisher;
import com.uit.web_server.product.domain.DomainEvent;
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
