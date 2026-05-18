package com.uit.e_commerce_recommendation_engine.product.application.query.merger;

import java.util.*;

public class Interleaver {
    private final Set<String> seenIds;

    public Interleaver(Set<String> seenIds) {
        this.seenIds = seenIds;
    }

    public Interleaver() {
        this.seenIds = new HashSet<>();
    }

    public <T extends IdSupplier> List<T> interleave(List<Iterator<T>> materials, int totalNeed) {
        var linked = new LinkedList<>(materials);
        List<T> merged = new ArrayList<>();
        while(!linked.isEmpty()) {
            var traverse = linked.iterator();
            // Traverse "linked"
            while(traverse.hasNext()) {
                var unit = traverse.next();
                if (!unit.hasNext()){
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

    public Set<String> getSeenIds() {
        return this.seenIds;
    }
}
