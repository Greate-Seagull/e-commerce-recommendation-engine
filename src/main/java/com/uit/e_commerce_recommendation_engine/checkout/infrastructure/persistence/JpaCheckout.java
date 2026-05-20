package com.uit.e_commerce_recommendation_engine.checkout.infrastructure.persistence;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Entity
@Table(name = "checkouts")
@Data
public class JpaCheckout {
    @Id
    private String id;
    private String accountId;
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "checkoutId")
    private List<JpaBoughtItem> items;
    private long total;
}
