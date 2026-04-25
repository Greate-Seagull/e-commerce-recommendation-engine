package com.uit.e_commerce_recommendation_engine.checkout.domain;

import java.util.List;
import java.util.UUID;

public class Checkout {
    private final String id;
    private final String accountId;
    private final List<BoughtItem> items;
    private final int total;

    public String getId() {
        return id;
    }

    public String getAccountId() {
        return accountId;
    }

    public List<BoughtItem> getItems() {
        return items;
    }

    public int getTotal() {
        return total;
    }

    public Checkout(List<BoughtItem> items, int total, String accountId) {
        this.id = UUID.randomUUID().toString();
        this.accountId = accountId;
        this.items = items;
        this.total = total;
    }
}
