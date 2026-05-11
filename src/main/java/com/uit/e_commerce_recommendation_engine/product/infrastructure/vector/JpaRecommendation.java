package com.uit.e_commerce_recommendation_engine.product.infrastructure.vector;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "recommendations")
@Data
public class JpaRecommendation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String accountId;
    private String productId;
    private double score;

    public JpaRecommendation(String accountId, String productId, double score) {
        this.accountId = accountId;
        this.productId = productId;
        this.score = score;
    }
}
