package com.uit.e_commerce_recommendation_engine.product.presentation.controller;

import com.uit.e_commerce_recommendation_engine.product.application.query.ProductQueryHandler;
import com.uit.e_commerce_recommendation_engine.product.application.query.core.best_seller.BestSellersRecommender;
import com.uit.e_commerce_recommendation_engine.product.application.query.core.collaborative_filtered.CollaborativeRecommender;
import com.uit.e_commerce_recommendation_engine.product.application.query.core.content_filtered.ContentRecommender;
import com.uit.e_commerce_recommendation_engine.product.application.query.core.hot_sale.HotSalesRecommender;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.persistence.JpaProduct;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.projection.JpaProductProjection;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.utility.MapstructProductMapper;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.ProductQuery;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.SummarizedProduct;
import com.uit.e_commerce_recommendation_engine.security.SecurityUtils;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.page.SearchResponse;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.page.SortableEntity;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.predicate.QueryDslPredicateBuilder;
import org.springframework.context.ApplicationContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Optional;

@RestController
@RequestMapping("/public/products")
public class PublicProductController {
    private final JpaProductProjection projection;
    private final MapstructProductMapper mapper;
    private final ProductQueryHandler queryHandler;
    private final ApplicationContext context;

    public PublicProductController(
            JpaProductProjection projection,
            MapstructProductMapper mapper,
            ProductQueryHandler queryHandler,
            ApplicationContext context
    ) {
        this.projection = projection;
        this.mapper = mapper;
        this.queryHandler = queryHandler;
        this.context = context;
    }

    @GetMapping
    @SortableEntity(SummarizedProduct.class)
    public ResponseEntity search(
            @ModelAttribute ProductQuery query,
            Pageable pageable
    ) {
        Page<JpaProduct> products = this.projection.findAll(QueryDslPredicateBuilder.from(query), pageable);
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
            @RequestParam(defaultValue = "20") int size
    ) {
        var session = this.context.getBean(CollaborativeRecommender.class);
        session.load(SecurityUtils.getAccountId(), Optional.empty(), size);
        return ResponseEntity.ok(session.getItems());
    }

    @GetMapping("/same-as-bought")
    public ResponseEntity sameAsBought(
            @RequestParam(defaultValue = "20") int size
    ) {
        var session = this.context.getBean(ContentRecommender.class);
        session.load(SecurityUtils.getAccountId(), Optional.empty(), size);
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
