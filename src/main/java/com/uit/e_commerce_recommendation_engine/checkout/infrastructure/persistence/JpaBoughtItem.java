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
    private String productName;
    private int quantity;
    private int barePrice;
    private String promotionId;
    private int discountValue;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "checkoutId", insertable = false, updatable = false)
    private JpaCheckout checkout;
}
