package com.uit.e_commerce_recommendation_engine.presentation.controller.promotion;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import java.time.ZonedDateTime;

@Entity
public class JpaPromotion {
    @Id
    private String id;
    private String accountId;
    private float value;
    private String type;
    private ZonedDateTime expiry;
}
