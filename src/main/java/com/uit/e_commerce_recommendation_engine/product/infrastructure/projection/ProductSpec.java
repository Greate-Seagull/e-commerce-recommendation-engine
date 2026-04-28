package com.uit.e_commerce_recommendation_engine.product.infrastructure.projection;

import com.uit.e_commerce_recommendation_engine.product.infrastructure.persistence.JpaProduct;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.CompleteProduct;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.ProductQuery;
import org.springframework.data.jpa.domain.Specification;

public class ProductSpec {
    public static Specification<JpaProduct> from(ProductQuery query) {
        return Specification
                .<JpaProduct>where(like("name", query.name()))

                .and(min("quantity", query.minQuantity()))
                .and(max("quantity", query.maxQuantity()))

                .and(min("price", query.minPrice()))
                .and(max("price", query.maxPrice()))

                .and(min("ratingScore", query.minRatingScore()))
                .and(max("ratingScore", query.maxRatingScore()))

                .and(min("ratingCount", query.minRatingCount()))
                .and(max("ratingCount", query.maxRatingCount()))

                .and(min("sellingCount", query.minSellingCount()))
                .and(max("sellingCount", query.maxSellingCount()));
    }

    private static <T> Specification<T> like(String attribute, String value) {
        return (root, query, criteriaBuilder) -> {
            if (value == null)
                return null;
            return criteriaBuilder.like(criteriaBuilder.lower(root.get(attribute)), "%" + value.toLowerCase() + "%");
        };
    }

    private static <T, Y extends Comparable<? super Y>>Specification<T> max(String attribute, Y threshold) {
        return ((root, query, criteriaBuilder) -> {
            if (threshold == null)
                return null;
            return criteriaBuilder.lessThanOrEqualTo(root.get(attribute), threshold);
        });
    }

    private static <T, Y extends Comparable<? super Y>> Specification<T> min(String attribute, Y threshold) {
        return ((root, query, criteriaBuilder) -> {
            if (threshold == null)
                return null;
            return criteriaBuilder.greaterThanOrEqualTo(root.get(attribute), threshold);
        });
    }
}
