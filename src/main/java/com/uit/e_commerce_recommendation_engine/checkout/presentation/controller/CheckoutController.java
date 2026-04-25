package com.uit.e_commerce_recommendation_engine.checkout.presentation.controller;

import com.uit.e_commerce_recommendation_engine.account.presentation.utility.SecurityUtils;
import com.uit.e_commerce_recommendation_engine.checkout.infrastructure.utility.MapstructCheckoutMapper;
import com.uit.e_commerce_recommendation_engine.checkout.application.command.CheckoutCommandHandler;
import com.uit.e_commerce_recommendation_engine.checkout.domain.Checkout;
import com.uit.e_commerce_recommendation_engine.checkout.presentation.view.CompleteCheckout;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/checkouts")
public class CheckoutController {
    private final CheckoutCommandHandler commandHandler;
    private final MapstructCheckoutMapper mapper;

    public CheckoutController(CheckoutCommandHandler commandHandler, MapstructCheckoutMapper mapper) {
        this.commandHandler = commandHandler;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity checkout() {
        Checkout checkout = this.commandHandler.checkout(SecurityUtils.currentAccountId());
        CompleteCheckout complete = this.mapper.toComplete(checkout);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(complete.id())
                .toUri();

        return ResponseEntity.created(location).body(complete);
    }
}
