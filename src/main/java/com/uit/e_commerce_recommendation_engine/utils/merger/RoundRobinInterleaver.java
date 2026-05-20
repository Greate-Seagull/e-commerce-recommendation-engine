package com.uit.e_commerce_recommendation_engine.utils.merger;

import java.util.*;

public record RoundRobinInterleaver(Set<String> seenIds) {

    public RoundRobinInterleaver() {
        this(new HashSet<>());
    }

    public <T extends IdSupplier> List<T> interleave(List<Iterator<T>> materials, int totalNeed) {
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
                if (!this.seenIds.contains(element.getId())) {
                    merged.add(element);
                    seenIds.add(element.getId());
                    if (merged.size() >= totalNeed)
                        return merged;
                }
            }
        }

        return merged;
    }
}
