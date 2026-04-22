package com.uit.e_commerce_recommendation_engine.presentation.controller.product;

import java.util.List;
import java.util.Optional;

public interface ProductRepository {
    void save(Product product);
    Optional<Product> getById(String productId);
    List<Product> getManyById(List<String> productIds);
}
