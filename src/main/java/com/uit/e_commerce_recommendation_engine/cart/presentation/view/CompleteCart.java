package com.uit.e_commerce_recommendation_engine.cart.presentation.view;

import java.util.List;

public record CompleteCart(
        List<CompleteLineItem> items
) {
}
