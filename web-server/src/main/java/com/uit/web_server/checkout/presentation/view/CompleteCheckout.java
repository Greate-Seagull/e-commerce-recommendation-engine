package com.uit.web_server.checkout.presentation.view;

import java.util.List;

public record CompleteCheckout(
        String id,
        String accountId,
        List<CompleteBoughtItem> items,
        int total
) {
}
