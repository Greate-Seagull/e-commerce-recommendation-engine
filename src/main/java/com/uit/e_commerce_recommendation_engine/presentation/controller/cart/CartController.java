package com.uit.e_commerce_recommendation_engine.presentation.controller.cart;

import com.uit.e_commerce_recommendation_engine.presentation.controller.product.CurrentAccount;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cart")
public class CartController {
    private final CartCommandHandler commandHandler;
    private final MapstructCartMapper mapper;

    public CartController(CartCommandHandler commandHandler, MapstructCartMapper mapper) {
        this.commandHandler = commandHandler;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity add(@CurrentAccount String accountId, @RequestBody CompleteLineItem request) {
        this.commandHandler.add(accountId, request);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity remove(@CurrentAccount String accountId, @PathVariable String productId) {
        this.commandHandler.remove(accountId, productId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/items")
    public ResponseEntity change(@CurrentAccount String accountId, @RequestBody List<LineItemModificationRequest> request) {
        Cart cart = this.commandHandler.change(accountId, request);
        List<LineItemModificationResponse> modified = this.mapper.toModification(cart);
        return ResponseEntity.ok(modified);
    }

    @GetMapping
    public ResponseEntity get(@CurrentAccount String accountId) {
        Cart cart = this.commandHandler.get(accountId);
        CompleteCart complete = this.mapper.toComplete(cart);
        return ResponseEntity.ok(complete);
    }
}
