package com.uit.e_commerce_recommendation_engine.presentation.controller.cart;

import com.uit.e_commerce_recommendation_engine.presentation.controller.product.CurrentAccount;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cart")
public class CartController {
    private final CartCommandHandler commandHandler;

    public CartController(CartCommandHandler commandHandler) {
        this.commandHandler = commandHandler;
    }

    @PostMapping
    public ResponseEntity add(@CurrentAccount String accountId, @RequestBody Lineitem request) {
        this.commandHandler.add(accountId, request);
        return ResponseEntity.noContent().build();
    }
}
