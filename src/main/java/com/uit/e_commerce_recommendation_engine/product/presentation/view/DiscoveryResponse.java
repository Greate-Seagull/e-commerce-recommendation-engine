package com.uit.e_commerce_recommendation_engine.product.presentation.view;

import java.util.List;

public record DiscoveryResponse<T>(
        List<T> data,
        Metadata metdata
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
    ) {}
}
