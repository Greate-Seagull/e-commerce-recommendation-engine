package com.uit.e_commerce_recommendation_engine.checkout.presentation.view;

public record BoughtItemQuery(
        String checkoutId,
        String productName,

        Integer fromQuantity,
        Integer toQuantity,

        Integer fromBarePrice,
        Integer toBarePrice,

        Integer fromDiscountValue,
        Integer toDiscountValue
) {
}
