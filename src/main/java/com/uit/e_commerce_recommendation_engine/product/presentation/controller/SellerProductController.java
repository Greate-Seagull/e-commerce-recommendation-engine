package com.uit.e_commerce_recommendation_engine.product.presentation.controller;

import com.uit.e_commerce_recommendation_engine.product.application.command.ProductCommandHandler;
import com.uit.e_commerce_recommendation_engine.product.domain.Product;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.persistence.repository.JpaProduct;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.projection.JpaProductProjection;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.utility.MapstructProductMapper;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.CompleteProduct;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.ProductCreation;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.ProductModification;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.ProductQuery;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.page.SearchResponse;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.page.SortableEntity;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.predicate.QueryDslPredicateBuilder;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/seller/products")
public class SellerProductController {
    private final ProductCommandHandler commandHandler;
    private final JpaProductProjection projection;
    private final MapstructProductMapper mapper;

    public SellerProductController(
            ProductCommandHandler commandHandler,
            JpaProductProjection projection,
            MapstructProductMapper mapper
    ) {
        this.commandHandler = commandHandler;
        this.projection = projection;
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

    @SortableEntity(JpaProduct.class)
    @GetMapping
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity searchSellingProducts(
            @AuthenticationPrincipal(expression = "claims['accountId']") String accountId,
            @ModelAttribute ProductQuery query,
            Pageable pageable
    ) {
        var items = this.projection.findAll(QueryDslPredicateBuilder.from(query, accountId), pageable);
        var mapped = items.map(this.mapper::toSummarized);
        return ResponseEntity.ok(SearchResponse.from(mapped, pageable));
    }
}
