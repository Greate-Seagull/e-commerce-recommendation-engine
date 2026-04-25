package com.uit.e_commerce_recommendation_engine.cart.presentation.view;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.NonNull;

@Getter
public class LineItemModification {
    private String productId;
    private Integer quantity;
    private String promotionId;

    public void setProductId(@NonNull String productId) {
        this.productId = productId;
    }

    public void setQuantity(Integer quantity) {
        if (quantity == null)
            quantity = 1;
        this.quantity = quantity;
    }

    public void setPromotionId(String promotionId) {
        if (promotionId == null)
            promotionId = "";
        this.promotionId = promotionId;
    }

    @JsonIgnore
    public boolean isPromotionPresent() {
        return !(promotionId == null || promotionId.isBlank());
    }
}
