package com.uit.e_commerce_recommendation_engine.product.presentation.controller;

import com.uit.e_commerce_recommendation_engine.account.presentation.utility.SecurityUtils;
import com.uit.e_commerce_recommendation_engine.product.application.command.ProductCommandHandler;
import com.uit.e_commerce_recommendation_engine.product.domain.Product;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.persistence.JpaProduct;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.persistence.JpaProductRepository;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.projection.ProductSpec;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.utility.MapstructProductMapper;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/products")
public class ProductController {
    private final ProductCommandHandler commandHandler;
    private final JpaProductRepository queryHandler;
    private final JpaProductProjection projection;
    private final MapstructProductMapper mapper;

    public ProductController(
            ProductCommandHandler commandHandler,
            JpaProductRepository queryHandler,
            JpaProductProjection projection,
            MapstructProductMapper mapper
    ) {
        this.commandHandler = commandHandler;
        this.queryHandler = queryHandler;
        this.projection = projection;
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

    @GetMapping
    public ResponseEntity search(
            @ModelAttribute ProductQuery query,
            Pageable pageable
    ) {
        Page<JpaProduct> products = this.queryHandler.findAll(ProductSpec.from(query), pageable);
        Page<SummarizedProduct> mapped = products.map(this.mapper::toSummarized);
        return ResponseEntity.ok(SearchResponse.from(mapped, pageable));
    }

    @GetMapping("/best-sellers")
    public ResponseEntity bestSellers(
            @Value("${app.product.popularity.decay}") Float decay,
            Pageable pageable
    ) {
        Page<BestSellingProduct> bestSellers = this.projection.findBestSellers(decay, pageable);
        return ResponseEntity.ok(SearchResponse.from(bestSellers, pageable));
    }

    @GetMapping("/hot-sales")
    public ResponseEntity hotSales(
            int discountWeight,
            int urgencyWeight,
            Pageable pageable
    ) {
        Page<HotSaleProduct> hotSales = this.projection.findHotSales(discountWeight, urgencyWeight, pageable);
        return ResponseEntity.ok(SearchResponse.from(hotSales, pageable));
    }
}
