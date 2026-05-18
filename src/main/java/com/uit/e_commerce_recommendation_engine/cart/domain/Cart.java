package com.uit.e_commerce_recommendation_engine.cart.domain;

import com.uit.e_commerce_recommendation_engine.cart.presentation.view.CompleteLineItem;
import com.uit.e_commerce_recommendation_engine.cart.presentation.view.LineItemModification;

import java.util.*;
import java.util.stream.Collectors;

public class Cart {
    private String accountId;
    private Map<String, LineItem> items = new HashMap<>();

    public Cart() {
    }

    public Cart(String accountId, Map<String, LineItem> lineitems) {
        this.accountId = accountId;
        this.items = lineitems;
    }

    public Cart(String accountId, Collection<LineItem> lineitems) {
        this.accountId = accountId;
        this.items = lineitems.stream()
                .collect(Collectors.toMap(
                        LineItem::getProductId,
                        item -> item)
                );
    }

    public String getAccountId() {
        return this.accountId;
    }

    public Map<String, LineItem> getItems() {
        return this.items;
    }

    public List<LineItem> getLineItems() {
        return Collections.unmodifiableList(this.items.values().stream().toList());
    }

    public void add(CompleteLineItem lineitem) {
        this.items.keySet().forEach(System.out::println);
        if (this.items.containsKey(lineitem.productId()))
            throw new IllegalArgumentException("Line item already exists");
        LineItem item = new LineItem(
                lineitem.productId(),
                lineitem.quantity(),
                lineitem.promotionId()
        );
        this.items.put(item.getProductId(), item);
    }

    public void change(List<LineItemModification> request) {
        for (LineItemModification lineitem : request) {
            var item = this.items.get(lineitem.getProductId());
            if (item == null)
                throw new IllegalArgumentException("Line item does not exist");

            item.change(lineitem);
        }
    }
}
