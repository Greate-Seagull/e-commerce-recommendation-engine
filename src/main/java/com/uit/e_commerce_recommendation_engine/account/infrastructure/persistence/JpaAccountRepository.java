package com.uit.e_commerce_recommendation_engine.account.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JpaAccountRepository extends JpaRepository<JpaAccount, String> {
    boolean existsByUsername(String username);

    Optional<JpaAccount> findByUsername(String username);
}
