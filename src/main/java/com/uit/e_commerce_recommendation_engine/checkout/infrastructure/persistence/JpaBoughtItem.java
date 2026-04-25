package com.uit.e_commerce_recommendation_engine.checkout.infrastructure.persistence;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "bought_items")
@Data
public class JpaBoughtItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String checkoutId;
    private String productId;
    private int quantity;
    private int barePrice;
    private String promotionId;
    private double discountValue;
}
