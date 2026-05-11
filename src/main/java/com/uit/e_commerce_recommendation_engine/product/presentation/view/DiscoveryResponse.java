package com.uit.e_commerce_recommendation_engine.product.presentation.view;

import org.springframework.data.domain.Pageable;

import java.util.List;

public record DiscoveryResponse<T>(
        List<T> data,
        Metadata metdata
) {
    public static <T> DiscoveryResponse<T> from(List<T> items, Pageable pageable) {
        return new DiscoveryResponse<>(
                items,
                Metadata.from(pageable)
        );
    }

    public record Metadata(
            int currentPage,
            boolean hasNext,
            int nextPage
    ) {
        public static Metadata from(Pageable pageable) {
            return new Metadata(
                    pageable.getPageNumber(),
                    true,
                    pageable.getPageNumber() + 1
            );
        }
    }
}
