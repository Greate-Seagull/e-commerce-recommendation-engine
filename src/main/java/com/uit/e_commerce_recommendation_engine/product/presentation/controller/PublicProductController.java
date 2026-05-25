package com.uit.e_commerce_recommendation_engine.product.presentation.controller;

import com.uit.e_commerce_recommendation_engine.product.application.port.ProductProjection;
import com.uit.e_commerce_recommendation_engine.product.application.query.ProductQueryHandler;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.persistence.repository.JpaProduct;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.projection.JpaProductProjection;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.projection.core.best_seller.BestSellersRecommender;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.projection.core.collaborative_filtered.CollaborativeRecommender;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.projection.core.content_filtered.ContentRecommender;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.projection.core.hot_sale.HotSalesRecommender;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.utility.MapstructProductMapper;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.MinimalProduct;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.ProductQuery;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.SummarizedProduct;
import com.uit.e_commerce_recommendation_engine.security.authentication.SecurityUtils;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.page.SearchResponse;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.page.SortableEntity;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.predicate.QueryDslPredicateBuilder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/public/products")
public class PublicProductController {
    private final JpaProductProjection jpaProjection;
    private final MapstructProductMapper mapper;
    private final ProductQueryHandler queryHandler;
    private final BestSellersRecommender bestSellersRecommender;
    private final HotSalesRecommender hotSalesRecommender;
    private final CollaborativeRecommender collaborativeRecommender;
    private final ContentRecommender contentRecommender;
    private final ProductProjection jdbcProjection;

    public PublicProductController(
            JpaProductProjection jpaProjection,
            MapstructProductMapper mapper,
            ProductQueryHandler queryHandler,
            BestSellersRecommender bestSellersRecommender,
            HotSalesRecommender hotSalesRecommender,
            CollaborativeRecommender collaborativeRecommender,
            ContentRecommender contentRecommender,
            ProductProjection jdbcProjection
    ) {
        this.jpaProjection = jpaProjection;
        this.mapper = mapper;
        this.queryHandler = queryHandler;
        this.bestSellersRecommender = bestSellersRecommender;
        this.hotSalesRecommender = hotSalesRecommender;
        this.collaborativeRecommender = collaborativeRecommender;
        this.contentRecommender = contentRecommender;
        this.jdbcProjection = jdbcProjection;
    }

    @GetMapping
    @SortableEntity(SummarizedProduct.class)
    public ResponseEntity search(
            @ModelAttribute ProductQuery query,
            Pageable pageable
    ) {
        Page<JpaProduct> products = this.jpaProjection.findAll(QueryDslPredicateBuilder.from(query), pageable);
        Page<SummarizedProduct> mapped = products.map(this.mapper::toSummarized);
        return ResponseEntity.ok(SearchResponse.from(mapped, pageable));
    }

    @GetMapping("/best-sellers")
    public ResponseEntity bestSellers(
            @RequestParam(defaultValue = "20") int size
    ) {
        var ids = this.bestSellersRecommender.retrieve(null, size);
        return ResponseEntity.ok(this.jdbcProjection.getSummarizedIn(
                ids.stream()
                        .map(MinimalProduct::getId)
                        .toList())
        );
    }

    @GetMapping("/hot-sales")
    public ResponseEntity hotSales(
            @RequestParam(defaultValue = "20") int size
    ) {
        var ids = this.hotSalesRecommender.retrieve(null, size);
        return ResponseEntity.ok(this.jdbcProjection.getSummarizedIn(
                ids.stream()
                        .map(MinimalProduct::getId)
                        .toList())
        );
    }

    @GetMapping("/around-you")
    public ResponseEntity aroundYou(
            @RequestParam(defaultValue = "20") int size
    ) {
        var ids = this.collaborativeRecommender.retrieve(SecurityUtils.getAccountId(), size);
        return ResponseEntity.ok(this.jdbcProjection.getSummarizedIn(
                ids.stream()
                        .map(MinimalProduct::getId)
                        .toList())
        );
    }

    @GetMapping("/same-as-bought")
    public ResponseEntity sameAsBought(
            @RequestParam(defaultValue = "20") int size
    ) {
        var ids = this.contentRecommender.retrieve(SecurityUtils.getAccountId(), size);
        return ResponseEntity.ok(this.jdbcProjection.getSummarizedIn(
                ids.stream()
                        .map(MinimalProduct::getId)
                        .toList())
        );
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
