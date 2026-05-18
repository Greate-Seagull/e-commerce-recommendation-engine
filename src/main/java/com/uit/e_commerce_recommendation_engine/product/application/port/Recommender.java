package com.uit.e_commerce_recommendation_engine.product.application.port;

import com.uit.e_commerce_recommendation_engine.product.application.query.cursor_based.CompositeCursor;
import com.uit.e_commerce_recommendation_engine.product.application.query.cursor_based.Cursor;

import java.util.Iterator;
import java.util.Optional;

public interface Recommender<T> {
    int getWeight();

    void load(Optional<String> accountId, Optional<CompositeCursor> cursor, final float sizePerWeight);

    void load(Optional<String> accountId, Cursor cursor, final float sizePerWeight);

    Cursor createCursor();

    Iterator<T> getItems();

    String getName();

    Cursor getCursor();
}
