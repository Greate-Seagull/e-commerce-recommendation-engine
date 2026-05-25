package com.uit.e_commerce_recommendation_engine.product.infrastructure.projection;

import com.uit.e_commerce_recommendation_engine.product.application.port.ProductProjection;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.SummarizedProduct;

import java.util.List;

//@Component
public class SpringDataProductProjection implements ProductProjection {
    private final JpaProductProjection projection;

    public SpringDataProductProjection(JpaProductProjection projection) {
        this.projection = projection;
    }

    @Override
    public List<SummarizedProduct> getSummarizedIn(List<String> list) {
        return this.projection.getSummarizedIn(list);
    }
}
