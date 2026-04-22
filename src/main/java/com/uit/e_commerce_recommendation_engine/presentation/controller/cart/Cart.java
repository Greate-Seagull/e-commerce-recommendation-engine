package com.uit.e_commerce_recommendation_engine.presentation.controller.cart;

import java.util.*;
import java.util.stream.Collectors;

public class Cart {
    private Map<String, Lineitem> lineitems = new HashMap<>();

    void add(LineItemCreation lineitem) {
        if (this.lineitems.containsKey(lineitem.productId()))
            throw new IllegalArgumentException("Line item already exists");
        Lineitem item = new Lineitem(
                lineitem.productId(),
                lineitem.quantity(),
                lineitem.promotionId()
        );
        this.lineitems.put(lineitem.productId(), item);
    }

    public void change(List<LineItemModification> request) {
        for (LineItemModification lineitem : request) {
            var item = this.lineitems.get(lineitem.getProductId());
            if (item == null)
                throw new IllegalArgumentException("Line item does not exist");

            item.change(lineitem);
        }
    }

    public boolean canRemove(String productId) {
        return this.lineitems.containsKey(productId);
    }
}
