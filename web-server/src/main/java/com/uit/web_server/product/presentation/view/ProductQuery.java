package com.uit.web_server.product.presentation.view;

public record ProductQuery(
        String id,
        String name,

        Integer minQuantity,
        Integer maxQuantity,

        Integer minPrice,
        Integer maxPrice,

        Float minRatingScore,
        Float maxRatingScore,

        Integer minRatingCount,
        Integer maxRatingCount,

        Integer minSellingCount,
        Integer maxSellingCount
) {
}
