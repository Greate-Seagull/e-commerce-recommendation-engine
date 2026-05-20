package com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.cursor;

import java.util.List;

public record DiscoveryResponse<T>(
        List<T> data,
        Metadata metadata
) {
    public static <T> DiscoveryResponse<T> from(List<T> items, String cursor) {
        return new DiscoveryResponse<>(
                items,
                new Metadata(
                        !items.isEmpty(),
                        cursor
                )
        );
    }

    public record Metadata(
            boolean hasNext,
            String nextCursor
    ) {
    }
}
