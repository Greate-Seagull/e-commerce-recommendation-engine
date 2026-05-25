package com.uit.e_commerce_recommendation_engine.checkout.presentation.controller;

import com.uit.e_commerce_recommendation_engine.checkout.application.command.CheckoutCommandHandler;
import com.uit.e_commerce_recommendation_engine.checkout.domain.Checkout;
import com.uit.e_commerce_recommendation_engine.checkout.infrastructure.utility.MapstructCheckoutMapper;
import com.uit.e_commerce_recommendation_engine.checkout.presentation.view.CompleteCheckout;
import com.uit.e_commerce_recommendation_engine.security.authentication.SecurityUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/me/checkouts")
public class MyCheckoutController {
    private final CheckoutCommandHandler commandHandler;
    private final MapstructCheckoutMapper mapper;

    public MyCheckoutController(CheckoutCommandHandler commandHandler, MapstructCheckoutMapper mapper) {
        this.commandHandler = commandHandler;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity checkout() {
        Checkout checkout = this.commandHandler.checkout(SecurityUtils.getRequiredAccountId());
        CompleteCheckout complete = this.mapper.toComplete(checkout);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(complete.id())
                .toUri();

        return ResponseEntity.created(location).body(complete);
    }
}
