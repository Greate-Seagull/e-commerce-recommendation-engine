package com.uit.e_commerce_recommendation_engine.product.infrastructure.persistence.repository;

import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.page.SortableField;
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
    @SortableField(isDefault = true)
    private String name;
    @SortableField()
    private int price;
    @SortableField()
    private int quantity;
    @SortableField()
    private float ratingScore = 0.0f;
    @SortableField()
    private int ratingCount = 0;
    @SortableField()
    private int sellingCount = 0;
    private String accountId;
    private ZonedDateTime createdAt;
}
