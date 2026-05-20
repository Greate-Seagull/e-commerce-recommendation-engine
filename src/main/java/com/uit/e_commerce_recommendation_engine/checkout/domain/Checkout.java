package com.uit.e_commerce_recommendation_engine.checkout.domain;

import java.util.List;
import java.util.UUID;

public class Checkout {
    private String id;
    private String accountId;
    private List<BoughtItem> items;
    private long total;

    public Checkout(String id, String accountId, List<BoughtItem> items, long total) {
        this.id = id;
        this.accountId = accountId;
        this.items = items;
        this.total = total;
    }

    private Checkout() {
    }

    public static Checkout create(List<BoughtItem> items, long total, String accountId) {
        var checkout = new Checkout();
        checkout.id = UUID.randomUUID().toString();
        checkout.accountId = accountId;
        checkout.items = items;
        checkout.total = total;
        return checkout;
    }

    public String getId() {
        return id;
    }

    public String getAccountId() {
        return accountId;
    }

    public List<BoughtItem> getItems() {
        return items;
    }

    public long getTotal() {
        return total;
    }
}
