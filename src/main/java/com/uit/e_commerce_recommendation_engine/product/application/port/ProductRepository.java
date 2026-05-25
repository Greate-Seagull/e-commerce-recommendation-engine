package com.uit.e_commerce_recommendation_engine.product.application.port;

import com.uit.e_commerce_recommendation_engine.product.domain.Product;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ProductRepository {
    void save(Product product);

    Optional<Product> getById(String productId);

    List<Product> getManyById(List<String> productIds);

    void saveMany(Collection<Product> products);

    void deleteById(String id);

    boolean existsByIdInAndAccountIdNot(List<String> productIds, String accountId);
}
