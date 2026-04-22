package com.uit.e_commerce_recommendation_engine.presentation.controller.checkout;

import java.util.ArrayList;
import java.util.List;

public class CheckoutCart {
    private String accountId;
    private List<RequestedItem> items;
    public Checkout checkout() {
        List<BoughtItem> boughtItems = new ArrayList<>();
        int total = 0;
        for (var requested: this.items) {
            BoughtItem bought = new BoughtItem(
                requested.getProductId(),
                requested.getQuantity(),
                requested.getBarePrice(),
                requested.getPromotionId(),
                requested.getDiscountValue()
            );
            boughtItems.add(bought);
            total += requested.computePrice();
        }

        Checkout checkout = new Checkout(
            boughtItems, total, accountId
        );

        return checkout;
    }
}
