package com.uit.e_commerce_recommendation_engine.cart.infrastructure.persistence;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "cart_items")
@Data
public class JpaCartItem {
    @EmbeddedId
    private JpaCartItemId id;
    private int quantity;
    private String promotionId;
}
