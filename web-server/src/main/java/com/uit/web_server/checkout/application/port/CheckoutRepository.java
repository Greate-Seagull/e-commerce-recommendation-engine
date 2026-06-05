package com.uit.web_server.checkout.application.port;

import com.uit.web_server.checkout.domain.Checkout;

import java.util.List;

public interface CheckoutRepository {
    void save(Checkout checkout);

    List<Checkout> getAll();
}
