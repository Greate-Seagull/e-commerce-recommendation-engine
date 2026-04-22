package com.uit.e_commerce_recommendation_engine.presentation.controller.cart;

import com.uit.e_commerce_recommendation_engine.presentation.controller.product.Product;
import com.uit.e_commerce_recommendation_engine.presentation.controller.promotion.Promotion;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Cart {
    private String id;
    private String accountId;
    private List<Lineitem> lineitems = new ArrayList<>();

    public static Cart create(Product product, Promotion promotion, Lineitem request, String accountId) {
        if (!product.isEnough(request.quantity()))
            throw new IllegalArgumentException("Product does not have enough quantity");

        Cart cart = new Cart();
        cart.id = UUID.randomUUID().toString();
        cart.accountId = accountId;
        cart.add(product, promotion, request.quantity());
        cart.computeTotal();
    }

    private void add(Product product, Promotion promotion, int quantity) {
        this.lineitems.add()
    }
}
