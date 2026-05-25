package com.uit.e_commerce_recommendation_engine.utils.merger;

import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class RoundRobinInterleaver {

    public <T> Merged<T> interleave(
            @NonNull Collection<? extends Iterator<T>> materials,
            @NonNull Collection<?> excluded,
            int totalNeed,
            IdExtractor<T> idExtractor
    ) {
        var seenIds = new HashSet<Object>(excluded);
        if (totalNeed == 0)
            return new Merged<>(seenIds, Collections.emptyList());

        var linked = new LinkedList<>(materials);
        List<T> merged = new ArrayList<>();
        while (!linked.isEmpty()) {
            var traverse = linked.iterator();
            // Traverse "linked"
            while (traverse.hasNext()) {
                var unit = traverse.next();
                if (!unit.hasNext()) {
                    traverse.remove();
                    continue;
                }

                var element = unit.next();
                var id = idExtractor.extract(element);
                if (!seenIds.contains(id)) {
                    merged.add(element);
                    seenIds.add(id);
                    if (merged.size() >= totalNeed)
                        return new Merged<>(seenIds, merged);
                }
            }
        }

        return new Merged<>(seenIds, merged);
    }

    @FunctionalInterface
    public interface IdExtractor<T> {
        Object extract(T supplier);
    }

    public record Merged<T>(
            Set<Object> seenIds,
            List<T> merged
    ) {
    }
}
