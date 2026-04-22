package com.uit.e_commerce_recommendation_engine.presentation.controller.checkout;

import com.uit.e_commerce_recommendation_engine.presentation.controller.cart.CartRepository;

public class CheckoutCommandHandler {
    private final CartRepository cartRepo;
    private final CheckoutRepository checkoutRepo;

    public CheckoutCommandHandler(CartRepository cartRepo, CheckoutRepository checkoutRepo) {
        this.cartRepo = cartRepo;
        this.checkoutRepo = checkoutRepo;
    }

    public Checkout checkout(String accountId) {
        CheckoutCart cart = this.cartRepo.getForCheckoutByAccount(accountId);
        Checkout checkout = cart.checkout();
        this.checkoutRepo.save(checkout);
        return checkout;
    }
}
