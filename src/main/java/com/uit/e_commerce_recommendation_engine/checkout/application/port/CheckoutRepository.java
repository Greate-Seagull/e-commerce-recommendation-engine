package com.uit.e_commerce_recommendation_engine.checkout.application.port;

import com.uit.e_commerce_recommendation_engine.checkout.domain.Checkout;

public interface CheckoutRepository {
    void save(Checkout checkout);
}
