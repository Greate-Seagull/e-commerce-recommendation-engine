package com.uit.e_commerce_recommendation_engine.cart.infrastructure.persistence;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class JpaCartItemId {
    private String accountId;
    private String productId;
}
