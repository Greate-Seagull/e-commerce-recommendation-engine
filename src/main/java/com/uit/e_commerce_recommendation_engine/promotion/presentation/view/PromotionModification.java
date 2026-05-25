package com.uit.e_commerce_recommendation_engine.promotion.presentation.view;

import lombok.Getter;

import java.util.List;

@Getter
public class PromotionModification {
    // default is missing
    private Integer value = null;
    private List<String> applies = null;

    public void setValue(Integer value) {
        if (value == null)
            value = 0;
        this.value = value;
    }

    public void setApplies(List<String> applies) {
        if (applies == null)
            applies = List.of();
        this.applies = applies;
    }
}
