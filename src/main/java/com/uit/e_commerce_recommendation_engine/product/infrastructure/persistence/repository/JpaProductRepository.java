package com.uit.e_commerce_recommendation_engine.product.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JpaProductRepository extends JpaRepository<JpaProduct, String> {
    boolean existsByIdInAndAccountIdNot(List<String> productIds, String accountId);
}
