package com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.cursor;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.cursor.type.Cursor;

import java.util.Map;
import java.util.Set;

public class MultiTenantCursor {
    @JsonTypeInfo(use = JsonTypeInfo.Id.CLASS, include = JsonTypeInfo.As.PROPERTY, property = "@class")
    Map<String, Cursor> cursors;
    Set<Object> seenIds;

    @JsonCreator
    public MultiTenantCursor(
            @JsonProperty("cursors") Map<String, Cursor> cursors,
            @JsonProperty("seenIds") Set<Object> seenIds
    ) {
        this.cursors = cursors;
        this.seenIds = seenIds;
    }

    public Cursor getCursor(String name) {
        return this.cursors.get(name);
    }

    public Set<Object> getSeenIds() {
        return this.seenIds;
    }

    public Map<String, Cursor> getCursors() {
        return cursors;
    }
}
