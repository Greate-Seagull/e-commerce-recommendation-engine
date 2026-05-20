package com.uit.e_commerce_recommendation_engine.product.presentation.controller;

import com.uit.e_commerce_recommendation_engine.product.application.command.ProductCommandHandler;
import com.uit.e_commerce_recommendation_engine.product.domain.Product;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.utility.MapstructProductMapper;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/products")
public class ProductController {
    private final ProductCommandHandler commandHandler;
    private final MapstructProductMapper mapper;

    public ProductController(
            ProductCommandHandler commandHandler,
            MapstructProductMapper mapper
    ) {
        this.commandHandler = commandHandler;
        this.mapper = mapper;
    }

    @PostMapping
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity submit(
            @AuthenticationPrincipal(expression = "claims['accountId']") String accountId,
            @RequestBody ProductCreation request
    ) {
        Product product = this.commandHandler.submit(accountId, request);
        CompleteProduct complete = this.mapper.toComplete(product);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(complete.id())
                .toUri();

        return ResponseEntity
                .created(location)
                .body(complete);
    }

    @PatchMapping("/{productId}")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity update(
            @AuthenticationPrincipal(expression = "claims['accountId']") String accountId,
            @PathVariable String productId,
            @RequestBody ProductModification request
    ) {
        Product product = this.commandHandler.update(accountId, productId, request);
        ProductModification modification = this.mapper.toModification(product);

        return ResponseEntity.ok(modification);
    }

    @DeleteMapping("/{productId}")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity delete(
            @AuthenticationPrincipal(expression = "claims['accountId']") String accountId,
            @PathVariable String productId
    ) {
        this.commandHandler.remove(accountId, productId);
        return ResponseEntity.noContent().build();
    }
}
