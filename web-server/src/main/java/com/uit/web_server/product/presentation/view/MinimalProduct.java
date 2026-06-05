package com.uit.web_server.product.presentation.view;

import com.uit.web_server.utils.merger.IdSupplier;

public record MinimalProduct(String id) implements IdSupplier {
    @Override
    public String getId() {
        return id;
    }
}
