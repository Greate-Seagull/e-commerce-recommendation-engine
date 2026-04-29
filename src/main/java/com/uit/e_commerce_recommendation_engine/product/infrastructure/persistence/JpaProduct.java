package com.uit.e_commerce_recommendation_engine.product.infrastructure.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.ZonedDateTime;

@Entity
@Table(name = "products")
@Getter
@Setter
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
    private ZonedDateTime createdAt;
}
