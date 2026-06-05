package com.uit.web_server.messaging.port;

import com.uit.web_server.product.domain.DomainEvent;

import java.util.List;

public interface InAppEventPublisher {
    void publish(DomainEvent event);

    void publish(List<DomainEvent> events);
}
