package com.uit.web_server.product.domain;

public class ProductSubmitted extends DomainEvent {
    public ProductSubmitted(String id) {
        super(id);
    }
}
