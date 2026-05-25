package com.uit.e_commerce_recommendation_engine.product.application.port;

import com.uit.e_commerce_recommendation_engine.product.presentation.view.SummarizedProduct;

import java.util.List;

public interface ProductProjection {
    List<SummarizedProduct> getSummarizedIn(List<String> list);
}
