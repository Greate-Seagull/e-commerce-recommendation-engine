package com.uit.e_commerce_recommendation_engine.presentation.controller.cart;

import java.util.Optional;

public class SpringDataCartRepository implements CartRepository {
    private final JpaCartRepository repo;
    @Override
    public Optional<Cart> getByAccount(String accountId) {
        return Optional.empty();
    }

    @Override
    public void save(Cart cart) {

    }
}
