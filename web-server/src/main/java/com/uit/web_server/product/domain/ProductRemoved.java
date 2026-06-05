package com.uit.web_server.product.domain;

public class ProductRemoved extends DomainEvent {
    public ProductRemoved(String id) {
        super(id);
    }
}
