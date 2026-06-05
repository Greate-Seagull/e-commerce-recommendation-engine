package com.uit.web_server.cart.application.port;

import com.uit.web_server.cart.domain.Cart;

public interface CartRepository {
    Cart getByAccount(String accountId);

    void save(Cart cart);

    void remove(String accountId, String productId);

    void clear(String accountId);
}
