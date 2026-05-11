package com.uit.e_commerce_recommendation_engine.product.presentation.controller;

import com.uit.e_commerce_recommendation_engine.product.application.command.ProductCommandHandler;
import com.uit.e_commerce_recommendation_engine.product.application.query.ProductQueryHandler;
import com.uit.e_commerce_recommendation_engine.product.domain.Product;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.persistence.JpaProduct;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.persistence.JpaProductRepository;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.projection.JpaProductProjection;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.projection.ProductSpec;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.utility.MapstructProductMapper;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.*;
import com.uit.e_commerce_recommendation_engine.security.SecurityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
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
    private final JpaProductRepository search;
    private final JpaProductProjection projection;
    private final MapstructProductMapper mapper;
    private final ProductQueryHandler queryHandler;

    public ProductController(
            ProductCommandHandler commandHandler,
            JpaProductRepository search,
            JpaProductProjection projection,
            MapstructProductMapper mapper,
            ProductQueryHandler queryHandler
    ) {
        this.commandHandler = commandHandler;
        this.search = search;
        this.projection = projection;
        this.mapper = mapper;
        this.queryHandler = queryHandler;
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

    @GetMapping
    public ResponseEntity search(
            @ModelAttribute ProductQuery query,
            Pageable pageable
    ) {
        Page<JpaProduct> products = this.search.findAll(ProductSpec.from(query), pageable);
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

    @DeleteMapping("/{productId}")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity delete(
            @AuthenticationPrincipal(expression = "claims['accountId']") String accountId,
            @PathVariable String productId
    ) {
        this.commandHandler.remove(accountId, productId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{productId}/similar")
    public ResponseEntity similar(
            @PathVariable String productId,
            @PageableDefault(
                    sort = {"ratingCount", "ratingScore"},
                    direction = Sort.Direction.DESC
            ) Pageable pageable
    ) {
        var accountId = SecurityUtils.getAccountId();
        var products = this.queryHandler.getSimilar(accountId, productId, pageable);
        return ResponseEntity.ok(SearchResponse.from(products, pageable));
    }

    @GetMapping("/discovery")
    public ResponseEntity discover(
            Pageable pageable
    ) {
        var accountId = SecurityUtils.getAccountId();
        var products = this.queryHandler.discover(accountId, pageable);
        return ResponseEntity.ok(DiscoveryResponse.from(products, pageable));
    }

    @PostMapping("refresh-recommendations")
    public ResponseEntity refreshRecommendations() {
        this.commandHandler.buildRecommendations();
        return ResponseEntity.noContent().build();
    }
}
