package com.uit.e_commerce_recommendation_engine.presentation.controller.checkout;

import java.util.List;
import java.util.UUID;

public class Checkout {
    private final String id;
    private final String accountId;
    private final List<BoughtItem> boughtItems;
    private final int total;

    public Checkout(List<BoughtItem> boughtItems, int total, String accountId) {
        this.id = UUID.randomUUID().toString();
        this.accountId = accountId;
        this.boughtItems = boughtItems;
        this.total = total;
    }
}
