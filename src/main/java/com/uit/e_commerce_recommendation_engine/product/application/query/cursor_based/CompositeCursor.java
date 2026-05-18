package com.uit.e_commerce_recommendation_engine.product.application.query.cursor_based;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.uit.e_commerce_recommendation_engine.product.application.port.Recommender;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.JpaSummarizedProduct;

import java.util.*;
import java.util.stream.Collectors;

public class CompositeCursor {
    Map<String, Cursor> cursors;
    Set<String> seenIds;

    @JsonCreator
    public CompositeCursor(
            @JsonProperty("cursors") Map<String, Cursor> cursors,
            @JsonProperty("seenIds") Set<String> seenIds
    ) {
        this.cursors = cursors;
        this.seenIds = seenIds;
    }

    public CompositeCursor(List<Recommender<JpaSummarizedProduct>> recommenders, Set<String> seenIds) {
        this.cursors = recommenders.stream()
                .collect(Collectors.toMap(
                        Recommender::getName,
                        Recommender::getCursor
                ));
        this.seenIds = seenIds;
    }

    public Cursor getCursor(String name) {
        return this.cursors.get(name);
    }

    public Set<String> getSeenIds() {
        return this.seenIds;
    }

    public Map<String, Cursor> getCursors() {
        return cursors;
    }
}
