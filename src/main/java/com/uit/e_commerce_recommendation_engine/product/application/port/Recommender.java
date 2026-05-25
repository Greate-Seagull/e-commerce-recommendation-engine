package com.uit.e_commerce_recommendation_engine.product.application.port;

import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.cursor.iterator.CursorTrackingIterator;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.cursor.type.Cursor;

import java.util.Optional;

public interface Recommender<T> {
    CursorTrackingIterator<T> retrieve(Optional<String> accountId, Cursor cursor, int size);
}
