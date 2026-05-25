package com.uit.e_commerce_recommendation_engine.promotion.presentation.controller;

import com.uit.e_commerce_recommendation_engine.promotion.application.command.PromotionCommandHandler;
import com.uit.e_commerce_recommendation_engine.promotion.domain.Promotion;
import com.uit.e_commerce_recommendation_engine.promotion.infrastructure.persistence.JpaPromotion;
import com.uit.e_commerce_recommendation_engine.promotion.infrastructure.projection.JpaPromotionProjection;
import com.uit.e_commerce_recommendation_engine.promotion.infrastructure.utility.MapStructPromotionMapper;
import com.uit.e_commerce_recommendation_engine.promotion.presentation.view.CompletePromotion;
import com.uit.e_commerce_recommendation_engine.promotion.presentation.view.PromotionCreation;
import com.uit.e_commerce_recommendation_engine.promotion.presentation.view.PromotionModification;
import com.uit.e_commerce_recommendation_engine.promotion.presentation.view.PromotionQuery;
import com.uit.e_commerce_recommendation_engine.security.authentication.SecurityUtils;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.page.SearchResponse;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.page.SortableEntity;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.predicate.QueryDslPredicateBuilder;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/seller/promotions")
public class SellerPromotionController {
    private final PromotionCommandHandler commandHandler;
    private final JpaPromotionProjection projection;
    private final MapStructPromotionMapper mapper;

    public SellerPromotionController(PromotionCommandHandler commandHandler, JpaPromotionProjection projection, MapStructPromotionMapper mapper) {
        this.commandHandler = commandHandler;
        this.projection = projection;
        this.mapper = mapper;
    }

    @PostMapping
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity create(
            @RequestBody PromotionCreation request
    ) {
        Promotion promotion = this.commandHandler.create(SecurityUtils.getRequiredAccountId(), request);
        CompletePromotion complete = this.mapper.toComplete(promotion);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(complete.id())
                .toUri();

        Link applyLink = linkTo(
                methodOn(SellerPromotionController.class).update(complete.id(), null))
                .withRel("applyProducts");
        EntityModel<CompletePromotion> resource = EntityModel.of(complete);
        resource.add(applyLink);

        return ResponseEntity.created(location).body(resource);
    }

    @PatchMapping("/{promotionId}")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity update(
            @PathVariable String promotionId,
            @RequestBody PromotionModification request
    ) {
        Promotion promotion = this.commandHandler.update(SecurityUtils.getRequiredAccountId(), promotionId, request);
        PromotionModification modified = this.mapper.toModification(promotion);
        return ResponseEntity.ok(modified);
    }

    @DeleteMapping("/{promotionId}")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity delete(
            @PathVariable String promotionId
    ) {
        this.commandHandler.delete(SecurityUtils.getRequiredAccountId(), promotionId);
        return ResponseEntity.noContent().build();
    }

    @SortableEntity(JpaPromotion.class)
    @GetMapping
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity searchPromotions(
            @AuthenticationPrincipal(expression = "claims['accountId']") String accountId,
            @ModelAttribute PromotionQuery query,
            Pageable pageable
    ) {
        var items = this.projection.findAll(QueryDslPredicateBuilder.from(query, accountId), pageable);
        var mapped = items.map(this.mapper::toSummarized);
        return ResponseEntity.ok(SearchResponse.from(mapped, pageable));
    }
}
