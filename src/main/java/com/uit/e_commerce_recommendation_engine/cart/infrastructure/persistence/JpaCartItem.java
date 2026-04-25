package com.uit.e_commerce_recommendation_engine.cart.infrastructure.persistence;

import jakarta.persistence.*;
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
