package com.uit.e_commerce_recommendation_engine.cart.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;

public interface JpaCartRepository extends JpaRepository<JpaCartItem, JpaCartItemId> {
    void deleteById(String accountId, String productId);

    Collection<JpaCartItem> findAllById_AccountId(String accountId);

    void deleteAllById_AccountId(String accountId);
}
