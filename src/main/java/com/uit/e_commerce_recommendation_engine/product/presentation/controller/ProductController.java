package com.uit.e_commerce_recommendation_engine.product.presentation.controller;

import com.uit.e_commerce_recommendation_engine.product.application.command.ProductCommandHandler;
import com.uit.e_commerce_recommendation_engine.product.application.query.*;
import com.uit.e_commerce_recommendation_engine.product.application.query.best_seller.BestSellersRecommender;
import com.uit.e_commerce_recommendation_engine.product.application.query.collaborative_filtered.CollaborativeRecommender;
import com.uit.e_commerce_recommendation_engine.product.application.query.content_filtered.ContentRecommender;
import com.uit.e_commerce_recommendation_engine.product.application.query.hot_sale.HotSalesRecommender;
import com.uit.e_commerce_recommendation_engine.product.domain.Product;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.persistence.JpaProduct;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.persistence.JpaProductRepository;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.projection.JpaProductProjection;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.projection.SpecificationConverter;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.utility.MapstructProductMapper;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.*;
import com.uit.e_commerce_recommendation_engine.security.SecurityUtils;
import org.springframework.context.ApplicationContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.net.URI;
import java.util.Optional;

@RestController
@RequestMapping("/products")
public class ProductController {
    private final ProductCommandHandler commandHandler;
    private final JpaProductRepository search;
    private final JpaProductProjection projection;
    private final MapstructProductMapper mapper;
    private final ProductQueryHandler queryHandler;
    private final ApplicationContext context;

    public ProductController(
            ProductCommandHandler commandHandler,
            JpaProductRepository search,
            JpaProductProjection projection,
            MapstructProductMapper mapper,
            ProductQueryHandler queryHandler,
            ApplicationContext context
    ) {
        this.commandHandler = commandHandler;
        this.search = search;
        this.projection = projection;
        this.mapper = mapper;
        this.queryHandler = queryHandler;
        this.context = context;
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

    @GetMapping
    public ResponseEntity search(
            @ModelAttribute ProductQuery query,
            Pageable pageable
    ) {
        Page<JpaProduct> products = this.search.findAll(SpecificationConverter.from(query), pageable);
        Page<SummarizedProduct> mapped = products.map(this.mapper::toSummarized);
        return ResponseEntity.ok(SearchResponse.from(mapped, pageable));
    }

    @GetMapping("/best-sellers")
    public ResponseEntity bestSellers(
            @RequestParam(defaultValue = "20") int size
    ) {
        var session = this.context.getBean(BestSellersRecommender.class);
        session.load(Optional.empty(), Optional.empty(), size);
        return ResponseEntity.ok(session.getItems());
    }

    @GetMapping("/hot-sales")
    public ResponseEntity hotSales(
            @RequestParam(defaultValue = "20") int size
    ) {
        var session = this.context.getBean(HotSalesRecommender.class);
        session.load(Optional.empty(), Optional.empty(), size);
        return ResponseEntity.ok(session.getItems());
    }

    @GetMapping("/around-you")
    public ResponseEntity aroundYou(
            @AuthenticationPrincipal(expression = "claims['accountId']") String accountId,
            @RequestParam(defaultValue = "20") int size
    ) {
        var session = this.context.getBean(CollaborativeRecommender.class);
        session.load(Optional.of(accountId), Optional.empty(), size);
        return ResponseEntity.ok(session.getItems());
    }

    @GetMapping("/same-as-bought")
    public ResponseEntity sameAsBought(
            @AuthenticationPrincipal(expression = "claims['accountId']") String accountId,
            @RequestParam(defaultValue = "20") int size
    ) {
        var session = this.context.getBean(ContentRecommender.class);
        session.load(Optional.of(accountId), Optional.empty(), size);
        return ResponseEntity.ok(session.getItems());
    }

    @GetMapping("/discovery")
    public ResponseEntity discover(
            @RequestParam(required = false) String token,
            @RequestParam(defaultValue = "20") int pageSize
    ) throws IOException {
        var accountId = SecurityUtils.getAccountId();
        var response = this.queryHandler.discover(accountId, token, pageSize);
        return ResponseEntity.ok(response);
    }
}
