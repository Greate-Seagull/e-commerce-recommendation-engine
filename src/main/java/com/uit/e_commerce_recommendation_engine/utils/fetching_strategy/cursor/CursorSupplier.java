package com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.cursor;

public interface CursorSupplier {
    String getId();

    Object getCursor();
}
