package com.uit.e_commerce_recommendation_engine.presentation.controller;

import java.util.Optional;

public interface ProductRepository {
    void save(Product product);

    Optional<Product> getById(String productId);
}
