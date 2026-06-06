package com.uit.web_server.checkout.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaCheckoutRepository extends JpaRepository<JpaCheckout, String> {

}
