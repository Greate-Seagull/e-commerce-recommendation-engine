package com.uit.e_commerce_recommendation_engine.account.presentation.controller;

import com.uit.e_commerce_recommendation_engine.checkout.infrastructure.persistence.JpaBoughtItem;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.persistence.JpaProduct;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.projection.JpaProductProjection;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.utility.MapstructProductMapper;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.page.SortableEntity;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.ProductQuery;
import com.uit.e_commerce_recommendation_engine.checkout.infrastructure.projection.JpaBoughtItemProjection;
import com.uit.e_commerce_recommendation_engine.checkout.infrastructure.utility.MapstructCheckoutMapper;
import com.uit.e_commerce_recommendation_engine.checkout.presentation.view.BoughtItemQuery;
import com.uit.e_commerce_recommendation_engine.promotion.infrastructure.persistence.JpaPromotion;
import com.uit.e_commerce_recommendation_engine.promotion.infrastructure.projection.JpaPromotionProjection;
import com.uit.e_commerce_recommendation_engine.promotion.infrastructure.utility.MapStructPromotionMapper;
import com.uit.e_commerce_recommendation_engine.promotion.presentation.view.PromotionQuery;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.predicate.QueryDslPredicateBuilder;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.page.SearchResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/me")
public class AccountController {
    private final JpaBoughtItemProjection boughtItemProjection;
    private final MapstructCheckoutMapper checkoutMapper;

    private final JpaProductProjection productProjection;
    private final MapstructProductMapper productMapper;

    private final JpaPromotionProjection promotionProjection;
    private final MapStructPromotionMapper promotionMapper;

    public AccountController(
            JpaBoughtItemProjection boughtItemProjection,
            MapstructCheckoutMapper checkoutMapper,
            JpaProductProjection productProjection,
            MapstructProductMapper productMapper,
            JpaPromotionProjection promotionProjection,
            MapStructPromotionMapper promotionMapper
    ) {
        this.boughtItemProjection = boughtItemProjection;
        this.checkoutMapper = checkoutMapper;
        this.productProjection = productProjection;
        this.productMapper = productMapper;
        this.promotionProjection = promotionProjection;
        this.promotionMapper = promotionMapper;
    }

    @SortableEntity(JpaBoughtItem.class)
    @GetMapping("/bought-products")
    public ResponseEntity searchBoughtProducts(
            @AuthenticationPrincipal(expression = "claims['accountId']") String accountId,
            @ModelAttribute BoughtItemQuery query,
            Pageable pageable
    ) {
        System.out.println(pageable.getSort());
        var items = this.boughtItemProjection.findAll(QueryDslPredicateBuilder.from(query, accountId), pageable);
        var mapped = items.map(this.checkoutMapper::toSummarized);
        return ResponseEntity.ok(SearchResponse.from(mapped, pageable));
    }

    @SortableEntity(JpaProduct.class)
    @GetMapping("/selling-products")
    public ResponseEntity searchSellingProducts(
            @AuthenticationPrincipal(expression = "claims['accountId']") String accountId,
            @ModelAttribute ProductQuery query,
            Pageable pageable
    ) {
        var items = this.productProjection.findAll(QueryDslPredicateBuilder.from(query, accountId), pageable);
        var mapped = items.map(this.productMapper::toSummarized);
        return ResponseEntity.ok(SearchResponse.from(mapped, pageable));
    }

    @SortableEntity(JpaPromotion.class)
    @GetMapping("/promotions")
    public ResponseEntity searchPromotions(
            @AuthenticationPrincipal(expression = "claims['accountId']") String accountId,
            @ModelAttribute PromotionQuery query,
            Pageable pageable
    ) {
        var items = this.promotionProjection.findAll(QueryDslPredicateBuilder.from(query, accountId), pageable);
        var mapped = items.map(this.promotionMapper::toSummarized);
        return ResponseEntity.ok(SearchResponse.from(mapped, pageable));
    }
}
