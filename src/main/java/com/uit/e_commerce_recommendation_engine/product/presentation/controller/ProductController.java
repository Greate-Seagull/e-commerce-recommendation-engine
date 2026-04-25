package com.uit.e_commerce_recommendation_engine.product.presentation.controller;

import com.uit.e_commerce_recommendation_engine.account.presentation.utility.CurrentAccount;
import com.uit.e_commerce_recommendation_engine.account.presentation.utility.SecurityUtils;
import com.uit.e_commerce_recommendation_engine.product.application.command.ProductCommandHandler;
import com.uit.e_commerce_recommendation_engine.product.domain.Product;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.utility.MapstructProductMapper;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.CompleteProduct;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.ProductCreation;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.ProductModification;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/products")
public class ProductController {
    private final ProductCommandHandler commandHandler;
    private final MapstructProductMapper mapper;

    public ProductController(ProductCommandHandler commandHandler, MapstructProductMapper mapper) {
        this.commandHandler = commandHandler;
        this.mapper = mapper;
    }

    @PostMapping
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity submit(
            @RequestBody ProductCreation request
    ) {
        Product product = this.commandHandler.submit(SecurityUtils.currentAccountId(), request);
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
            @PathVariable String productId,
            @RequestBody ProductModification request
    ) {
        Product product = this.commandHandler.update(SecurityUtils.currentAccountId(), productId, request);
        ProductModification modification = this.mapper.toModification(product);

        return ResponseEntity.ok(modification);
    }
}
