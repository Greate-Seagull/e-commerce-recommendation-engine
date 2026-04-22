package com.uit.e_commerce_recommendation_engine.presentation.controller.product;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class JpaProduct {
    @Id
    private String id;
    private String name;
    private int price;
    private int quantity;
    private float ratingScore = 0.0f;
    private int ratingCount = 0;
    private int sellingCount = 0;
    private String accountId;
}
