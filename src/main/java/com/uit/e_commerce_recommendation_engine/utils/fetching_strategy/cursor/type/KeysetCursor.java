package com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.cursor.type;

public record KeysetCursor(
        String id,
        float score
) implements Cursor {
}
