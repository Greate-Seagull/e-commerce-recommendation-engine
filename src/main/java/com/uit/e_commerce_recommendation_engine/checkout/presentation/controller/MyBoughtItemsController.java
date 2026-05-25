package com.uit.e_commerce_recommendation_engine.checkout.presentation.controller;

import com.uit.e_commerce_recommendation_engine.checkout.infrastructure.persistence.JpaBoughtItem;
import com.uit.e_commerce_recommendation_engine.checkout.infrastructure.projection.JpaBoughtItemProjection;
import com.uit.e_commerce_recommendation_engine.checkout.infrastructure.utility.MapstructCheckoutMapper;
import com.uit.e_commerce_recommendation_engine.checkout.presentation.view.BoughtItemQuery;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.page.SearchResponse;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.page.SortableEntity;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.predicate.QueryDslPredicateBuilder;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/me/bought-products")
public class MyBoughtItemsController {
    private final JpaBoughtItemProjection projection;
    private final MapstructCheckoutMapper checkoutMapper;

    public MyBoughtItemsController(JpaBoughtItemProjection projection, MapstructCheckoutMapper checkoutMapper) {
        this.projection = projection;
        this.checkoutMapper = checkoutMapper;
    }

    @SortableEntity(JpaBoughtItem.class)
    @GetMapping
    public ResponseEntity searchBoughtProducts(
            @AuthenticationPrincipal(expression = "claims['accountId']") String accountId,
            @ModelAttribute BoughtItemQuery query,
            Pageable pageable
    ) {
        var items = this.projection.findAll(QueryDslPredicateBuilder.from(query, accountId), pageable);
        var mapped = items.map(this.checkoutMapper::toSummarized);
        return ResponseEntity.ok(SearchResponse.from(mapped, pageable));
    }
}
