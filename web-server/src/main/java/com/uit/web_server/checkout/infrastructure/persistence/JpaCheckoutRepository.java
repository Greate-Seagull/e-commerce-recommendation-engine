package com.uit.web_server.checkout.infrastructure.persistence;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface JpaCheckoutRepository extends JpaRepository<JpaCheckout, String> {
    @Modifying // Tells Hibernate this is a write operation
    @Transactional
    @Query(value = """
            REFRESH MATERIALIZE
            """,
            nativeQuery = true
    )
    void materialize();
}
