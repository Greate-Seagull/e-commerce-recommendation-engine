package com.uit.e_commerce_recommendation_engine.presentation.controller.cart;

import java.util.Optional;

public interface CartRepository {
    Optional<Cart> getByAccount(String accountId);

    void save(Cart cart);
}
