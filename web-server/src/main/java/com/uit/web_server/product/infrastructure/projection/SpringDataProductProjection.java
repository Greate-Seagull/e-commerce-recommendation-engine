package com.uit.web_server.product.infrastructure.projection;

import com.uit.web_server.product.application.port.ProductProjection;
import com.uit.web_server.product.presentation.view.SummarizedProduct;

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
