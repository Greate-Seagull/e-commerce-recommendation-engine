package com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.cursor.iterator;

import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.cursor.type.Cursor;

import java.util.Iterator;

public interface CursorTrackingIterator<T> extends Iterator<T> {
    Cursor getCursor();
}

