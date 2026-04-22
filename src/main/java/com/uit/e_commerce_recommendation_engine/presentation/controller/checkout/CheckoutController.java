package com.uit.e_commerce_recommendation_engine.presentation.controller.checkout;

import com.uit.e_commerce_recommendation_engine.presentation.controller.cart.Cart;
import com.uit.e_commerce_recommendation_engine.presentation.controller.product.CurrentAccount;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/checkouts")
public class CheckoutController {
    private final CheckoutCommandHandler commandHandler;
    private final MapstructCheckoutMapper mapper;

    public CheckoutController(CheckoutCommandHandler commandHandler, MapstructCheckoutMapper mapper) {
        this.commandHandler = commandHandler;
        this.mapper = mapper;
    }

    public ResponseEntity checkout(@CurrentAccount String accountId) {
        Checkout checkout = this.commandHandler.checkout(accountId);
        CompleteCheckout complete = this.mapper.toComplete(checkout);
        return ResponseEntity.ok(complete);
    }
}
