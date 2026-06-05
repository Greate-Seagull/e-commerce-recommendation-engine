package com.uit.web_server.product.application.port;

import com.uit.web_server.product.presentation.view.SummarizedProduct;

import java.util.List;

public interface ProductProjection {
    List<SummarizedProduct> getSummarizedIn(List<String> list);
}
