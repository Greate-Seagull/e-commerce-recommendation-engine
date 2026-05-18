package com.uit.e_commerce_recommendation_engine.checkout.domain;

import com.uit.e_commerce_recommendation_engine.product.domain.Product;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class CheckoutCart {
    private final String accountId;
    private final List<RequestedItem> items;

    public CheckoutCart(String accountId, List<RequestedItem> items) {
        this.accountId = accountId;
        this.items = items;
    }

    public Checkout checkout() {
        List<BoughtItem> boughtItems = new ArrayList<>();
        int total = 0;
        for (var requested : this.items) {
            requested.checkout();
            BoughtItem order = requested.print();
            boughtItems.add(order);
            total += order.total();
        }

        return Checkout.create(
                boughtItems, total, accountId
        );
    }

    public Collection<Product> getProducts() {
        return this.items.stream().map(RequestedItem::getProduct).toList();
    }
}
