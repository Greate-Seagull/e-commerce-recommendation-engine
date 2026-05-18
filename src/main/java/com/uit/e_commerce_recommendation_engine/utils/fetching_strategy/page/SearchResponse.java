package com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.page;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public record SearchResponse<T>(
        List<T> data,
        Metadata metadata
) {
    public static <T> SearchResponse<T> from(Page<T> result, Pageable pageable) {
        return new SearchResponse<>(
                result.getContent(),
                Metadata.from(result, pageable)
        );
    }

    public record Metadata(
            List<Sort> sort,
            Pagination pagination
    ) {
        public static <T> Metadata from(Page<T> result, Pageable pageable) {
            return new Metadata(
                    Sort.from(pageable),
                    Pagination.from(result)
            );
        }

        public record Sort(
                String name, String direction
        ) {
            public static List<Sort> from(Pageable pageable) {
                return pageable.getSort().stream()
                        .map(order -> new Sort(
                                order.getProperty(),
                                order.getDirection().name()
                        ))
                        .toList();
            }
        }

        public record Pagination(
                int page,
                int size,
                int last,
                int elements
        ) {
            public static <T> Pagination from(Page<T> result) {
                return new Pagination(
                        result.getNumber(),
                        result.getSize(),
                        result.getTotalPages(),
                        (int) result.getTotalElements()
                );
            }
        }
    }
}
