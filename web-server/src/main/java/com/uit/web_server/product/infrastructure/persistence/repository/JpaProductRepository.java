package com.uit.web_server.product.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JpaProductRepository extends JpaRepository<JpaProduct, String> {
    boolean existsByIdInAndAccountIdNot(List<String> productIds, String accountId);
}
