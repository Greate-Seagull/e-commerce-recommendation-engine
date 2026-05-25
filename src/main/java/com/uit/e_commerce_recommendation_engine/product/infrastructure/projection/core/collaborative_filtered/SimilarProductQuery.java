package com.uit.e_commerce_recommendation_engine.product.infrastructure.projection.core.collaborative_filtered;

import java.util.List;

public record SimilarProductQuery(
        List<String> excluded
) {
    public static SimilarProductQueryBuilder Builder() {
        return new SimilarProductQueryBuilder();
    }

    static public class SimilarProductQueryBuilder {
        private List<String> excluded = List.of();

        public SimilarProductQueryBuilder() {
        }

        public SimilarProductQuery build() {
            return new SimilarProductQuery(excluded);
        }

        public SimilarProductQueryBuilder exclude(List<String> items) {
            this.excluded = items;
            return this;
        }
    }
}
