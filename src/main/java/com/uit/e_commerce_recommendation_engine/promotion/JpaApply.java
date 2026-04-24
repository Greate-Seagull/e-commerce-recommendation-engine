package com.uit.e_commerce_recommendation_engine.promotion;

import jakarta.persistence.*;
import lombok.Setter;

@Entity
@Table(name = "applies")
@Setter
public class JpaApply {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private int id;
    private String promotionId;
    private String productId;
}
