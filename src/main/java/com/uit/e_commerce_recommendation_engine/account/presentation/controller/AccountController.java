package com.uit.e_commerce_recommendation_engine.account.presentation.controller;

import com.uit.e_commerce_recommendation_engine.account.application.command.AccountCommandHandler;
import com.uit.e_commerce_recommendation_engine.checkout.infrastructure.projection.JpaBoughtItemProjection;
import com.uit.e_commerce_recommendation_engine.checkout.infrastructure.projection.JpaCheckoutProjection;
import com.uit.e_commerce_recommendation_engine.checkout.infrastructure.utility.MapstructCheckoutMapper;
import com.uit.e_commerce_recommendation_engine.checkout.presentation.view.BoughtItemQuery;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.projection.SpecificationConverter;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.SearchResponse;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.SummarizedProduct;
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
    private final AccountCommandHandler commandHandler;
    private final JpaBoughtItemProjection boughtItemProjection;
    private final MapstructCheckoutMapper checkoutMapper;

    public AccountController(
            AccountCommandHandler commandHandler,
            JpaBoughtItemProjection boughtItemProjection, MapstructCheckoutMapper checkoutMapper
    ) {
        this.commandHandler = commandHandler;
        this.boughtItemProjection = boughtItemProjection;
        this.checkoutMapper = checkoutMapper;
    }

    @GetMapping("/bought-products")
    public ResponseEntity search(
            @AuthenticationPrincipal(expression = "claims['accountId']") String accountId,
            @ModelAttribute BoughtItemQuery query,
            Pageable pageable
    ) {
        var items = this.boughtItemProjection.findAll(SpecificationConverter.from(query, accountId), pageable);
        var mapped = items.map(this.checkoutMapper::toSummarized);
        return ResponseEntity.ok(SearchResponse.from(mapped, pageable));
    }
}
