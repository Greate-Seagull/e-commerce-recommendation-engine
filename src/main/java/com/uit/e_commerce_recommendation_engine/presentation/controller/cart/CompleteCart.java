package com.uit.e_commerce_recommendation_engine.presentation.controller.cart;

import java.util.List;

public record CompleteCart(
        List<CompleteLineItem> items
) {
}
