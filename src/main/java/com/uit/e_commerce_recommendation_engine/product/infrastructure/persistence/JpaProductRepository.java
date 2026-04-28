package com.uit.e_commerce_recommendation_engine.product.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface JpaProductRepository extends JpaRepository<JpaProduct, String>, JpaSpecificationExecutor<JpaProduct> {
}
