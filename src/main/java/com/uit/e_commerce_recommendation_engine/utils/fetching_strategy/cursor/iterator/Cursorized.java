package com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.cursor.iterator;

import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.cursor.type.Cursor;

public record Cursorized<T>(
        T data,
        Cursor cursor
) {
}
