package com.uit.e_commerce_recommendation_engine.cart.application.port;

//import com.uit.e_commerce_recommendation_engine.checkout.CheckoutCart;

import com.uit.e_commerce_recommendation_engine.cart.domain.Cart;

public interface CartRepository {
    Cart getByAccount(String accountId);

    void save(Cart cart);

    void remove(String accountId, String productId);

//    CheckoutCart getForCheckoutByAccount(String accountId);
}
