package com.uit.e_commerce_recommendation_engine.checkout.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaCheckoutRepository extends JpaRepository<JpaCheckout, String> {
}
