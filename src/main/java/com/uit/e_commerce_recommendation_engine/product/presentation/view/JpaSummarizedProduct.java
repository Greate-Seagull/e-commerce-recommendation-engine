package com.uit.e_commerce_recommendation_engine.product.presentation.view;

import com.uit.e_commerce_recommendation_engine.product.application.query.merger.IdSupplier;

public interface JpaSummarizedProduct extends IdSupplier {
    String getId();
    String getName();
    int getQuantity();
    int getPrice();
    float getRatingScore();
    int getRatingCount();
    int getSellingCount();
}
