package com.uit.e_commerce_recommendation_engine.checkout.presentation.view;

import java.util.List;

public record CompleteCheckout(
        String id,
        String accountId,
        List<CompleteBoughtItem> items,
        int total
) {
}
