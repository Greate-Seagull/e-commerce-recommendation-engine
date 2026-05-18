package com.uit.e_commerce_recommendation_engine.product.application.query.cursor_based;

public interface CursorSupplier {
    String getId();

    Object getCursor();
}
