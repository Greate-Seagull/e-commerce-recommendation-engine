package com.uit.web_server.cart.presentation.view;

import java.util.List;

public record CompleteCart(
        List<CompleteLineItem> items
) {
}
