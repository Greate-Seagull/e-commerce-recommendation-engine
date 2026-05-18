package com.uit.e_commerce_recommendation_engine.product.application.query.cursor_based;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class Cursor {
    Object current;

    @JsonCreator
    public Cursor(@JsonProperty("current") Object current) {
        this.current = current;
    }

    public void update(Object unit) {
        this.current = unit;
    }

    public Object getCurrent() {
        return current;
    }
}
