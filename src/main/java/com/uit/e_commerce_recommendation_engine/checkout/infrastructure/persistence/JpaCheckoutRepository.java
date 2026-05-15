package com.uit.e_commerce_recommendation_engine.checkout.infrastructure.persistence;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaCheckoutRepository extends JpaRepository<JpaCheckout, String> {
    @Modifying // Tells Hibernate this is a write operation
    @Transactional
    @Query(value = """
          INSERT INTO flattened_bought_items (surrogate_account_id, surrogate_product_id, quantity) 
          SELECT surrogate_account_ids.id, 
                 surrogate_product_ids.id,
                 SUM(bought_items.quantity)
          FROM bought_items 
          JOIN checkouts ON checkouts.id = bought_items.checkout_id
          JOIN surrogate_account_ids ON surrogate_account_ids.account_id = checkouts.account_id
          JOIN surrogate_product_ids ON surrogate_product_ids.product_id = bought_items.product_id
          GROUP BY surrogate_account_ids.id, surrogate_product_ids.id 
          ON CONFLICT (surrogate_account_id, surrogate_product_id)
          DO UPDATE SET
                    quantity = EXCLUDED.quantity
           """,
            nativeQuery = true
    )
    void materialize();
}
