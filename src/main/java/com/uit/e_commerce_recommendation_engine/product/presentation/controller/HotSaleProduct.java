package com.uit.e_commerce_recommendation_engine.product.presentation.controller;

public interface HotSaleProduct {
    String getId();
    String getName();
    int getQuantity();
    int getPrice();
    float getRatingScore();
    int getRatingCount();
    int getSellingCount();
    float getScore();
}
