package com.uit.e_commerce_recommendation_engine.cart;

import com.uit.e_commerce_recommendation_engine.checkout.CheckoutCart;

public interface CartRepository {
    Cart getByAccount(String accountId);

    void save(Cart cart);

    void remove(String accountId, String productId);

    CheckoutCart getForCheckoutByAccount(String accountId);
}
