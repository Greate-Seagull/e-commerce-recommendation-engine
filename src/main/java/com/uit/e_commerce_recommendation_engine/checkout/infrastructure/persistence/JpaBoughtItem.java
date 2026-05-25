package com.uit.e_commerce_recommendation_engine.checkout.infrastructure.persistence;

import com.uit.e_commerce_recommendation_engine.product.infrastructure.persistence.repository.JpaProduct;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.page.SortableField;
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
    @SortableField(isDefault = true)
    private String productName;
    @SortableField
    private int quantity;
    @SortableField
    private int barePrice;
    private String promotionId;
    @SortableField
    private int discountValue;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "checkoutId", insertable = false, updatable = false)
    private JpaCheckout checkout;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "productId", insertable = false, updatable = false)
    private JpaProduct product;
}
