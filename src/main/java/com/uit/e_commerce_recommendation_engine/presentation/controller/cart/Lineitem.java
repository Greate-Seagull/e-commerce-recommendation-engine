package com.uit.e_commerce_recommendation_engine.presentation.controller.cart;

import java.util.Optional;

public record Lineitem(String productId, int quantity, String promotionId) {
}
