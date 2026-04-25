package com.uit.e_commerce_recommendation_engine.cart.presentation.controller;

import com.uit.e_commerce_recommendation_engine.account.presentation.utility.SecurityUtils;
import com.uit.e_commerce_recommendation_engine.cart.application.command.CartCommandHandler;
import com.uit.e_commerce_recommendation_engine.cart.domain.Cart;
import com.uit.e_commerce_recommendation_engine.cart.infrastructure.utility.MapstructCartMapper;
import com.uit.e_commerce_recommendation_engine.cart.presentation.view.CartModification;
import com.uit.e_commerce_recommendation_engine.cart.presentation.view.CompleteCart;
import com.uit.e_commerce_recommendation_engine.cart.presentation.view.CompleteLineItem;
import com.uit.e_commerce_recommendation_engine.cart.presentation.view.LineItemModification;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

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
    public ResponseEntity add(@RequestBody CompleteLineItem request) {
        Cart cart = this.commandHandler.add(SecurityUtils.currentAccountId(), request);
        CompleteCart complete = this.mapper.toComplete(cart);

        Link removeItemLink = linkTo(
                methodOn(CartController.class).remove(request.productId()))
                .withRel("removeItem");
        Link changeItemLink = linkTo(
                methodOn(CartController.class).change(null))
                .withRel("changeItem");
        EntityModel<CompleteCart> resource = EntityModel.of(complete);
        resource.add(removeItemLink, changeItemLink);

        return ResponseEntity.ok(resource);
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity remove(@PathVariable String productId) {
        this.commandHandler.remove(SecurityUtils.currentAccountId(), productId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/items")
    public ResponseEntity change(@RequestBody List<LineItemModification> request) {
        Cart cart = this.commandHandler.change(SecurityUtils.currentAccountId(), request);
        CartModification modified = this.mapper.toModification(cart);
        return ResponseEntity.ok(modified.items());
    }

    @GetMapping
    public ResponseEntity get() {
        Cart cart = this.commandHandler.get(SecurityUtils.currentAccountId());
        CompleteCart complete = this.mapper.toComplete(cart);
        return ResponseEntity.ok(complete.items());
    }
}
