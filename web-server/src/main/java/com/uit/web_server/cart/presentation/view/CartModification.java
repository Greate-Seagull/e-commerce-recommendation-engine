package com.uit.web_server.cart.presentation.view;

import java.util.List;

public record CartModification(List<LineItemModification> items) {
}
