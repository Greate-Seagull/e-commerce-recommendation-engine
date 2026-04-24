package com.uit.e_commerce_recommendation_engine.cart;

import java.util.List;

public record CompleteCart(
        List<CompleteLineItem> items
) {
}
