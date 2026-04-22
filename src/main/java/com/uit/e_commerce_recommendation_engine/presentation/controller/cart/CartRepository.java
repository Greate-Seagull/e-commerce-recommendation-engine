package com.uit.e_commerce_recommendation_engine.presentation.controller.cart;

import com.uit.e_commerce_recommendation_engine.presentation.controller.checkout.CheckoutCart;

import java.util.Optional;

public interface CartRepository {
    Cart getByAccount(String accountId);

    void save(Cart cart);

    void remove(String accountId, String productId);

    CheckoutCart getForCheckoutByAccount(String accountId);
}
