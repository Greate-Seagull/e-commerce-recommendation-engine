package com.uit.e_commerce_recommendation_engine.product.presentation.view;

import com.uit.e_commerce_recommendation_engine.utils.merger.IdSupplier;

public record MinimalProduct(String id) implements IdSupplier {
    @Override
    public String getId() {
        return id;
    }
}
