package com.uit.web_server.checkout.presentation.view;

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
