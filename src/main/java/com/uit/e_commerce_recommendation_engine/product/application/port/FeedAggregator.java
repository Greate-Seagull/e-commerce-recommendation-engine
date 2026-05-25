package com.uit.e_commerce_recommendation_engine.product.application.port;

import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.cursor.MultiTenantCursor;
import com.uit.e_commerce_recommendation_engine.utils.merger.IdSupplier;
import com.uit.e_commerce_recommendation_engine.utils.merger.RoundRobinInterleaver;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class FeedAggregator<T extends IdSupplier> {
    private final Map<String, FeedContext<T>> contextMap;
    private final RoundRobinInterleaver interleaver;
    private final FallbackService<T> fallback;

    public FeedAggregator(
            List<FeedContext<T>> contexts,
            RoundRobinInterleaver interleaver,
            FallbackService<T> fallback
    ) {
        this.contextMap = contexts.stream()
                .collect(Collectors.toMap(
                        FeedContext::name,
                        context -> context
                ));
        this.interleaver = interleaver;
        this.fallback = fallback;
    }

    public FeedResult<T> aggregate(Optional<String> accountId, Optional<MultiTenantCursor> cursor, int pageSize) {
        // Client error
        if (pageSize <= 0)
            return FeedResult.empty(cursor.orElse(null));

        var contexts = this.contextMap.values();
        int total_weight = contexts.stream()
                .mapToInt(FeedContext::weight)
                .sum();

        // Internal error
        if (total_weight <= 0)
            return FeedResult.empty(cursor.orElse(null));

        var iteratorMap = contexts.parallelStream()
                .collect(Collectors.toMap(
                        FeedContext::name,
                        context -> context.recommender.retrieve(
                                accountId,
                                cursor.map(c -> c.getCursor(context.name))
                                        .orElse(null),
                                this.getSlotSize(pageSize, context, total_weight)
                        )
                ));

        var interleft = this.interleaver.interleave(
                iteratorMap.values(),
                cursor.map(MultiTenantCursor::getSeenIds).orElse(Collections.emptySet()),
                pageSize,
                IdSupplier::getId
        );

        var merged = interleft.merged();
        int remaining = pageSize - merged.size();
        if (remaining > 0)
            merged.addAll(this.fallback.complement(remaining));

        var cursorMap = iteratorMap.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().getCursor()
                ));
        var updatedCursor = new MultiTenantCursor(
                cursorMap,
                interleft.seenIds()
        );

        return new FeedResult<>(
                updatedCursor,
                merged
        );
    }

    private int getSlotSize(int pageSize, FeedContext context, int total_weight) {
        return (int) Math.ceil(1.0 * pageSize / total_weight * context.weight());
    }

    public record FeedContext<T>(
            String name,
            int weight,
            Recommender<T> recommender
    ) {
    }

    public record FeedResult<T>(
            MultiTenantCursor cursor,
            List<T> result
    ) {
        static public <T> FeedResult<T> empty(MultiTenantCursor cursor) {
            return new FeedResult<>(cursor, Collections.emptyList());
        }
    }
}
