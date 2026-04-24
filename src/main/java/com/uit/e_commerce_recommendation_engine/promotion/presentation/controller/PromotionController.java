package com.uit.e_commerce_recommendation_engine.promotion.presentation.controller;

import com.uit.e_commerce_recommendation_engine.account.presentation.utility.SecurityUtils;
import com.uit.e_commerce_recommendation_engine.promotion.application.command.PromotionCommandHandler;
import com.uit.e_commerce_recommendation_engine.promotion.domain.Promotion;
import com.uit.e_commerce_recommendation_engine.promotion.infrastructure.utility.MapStructPromotionMapper;
import com.uit.e_commerce_recommendation_engine.promotion.presentation.view.CompletePromotion;
import com.uit.e_commerce_recommendation_engine.promotion.presentation.view.PromotionCreation;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/promotions")
public class PromotionController {
    private final PromotionCommandHandler commandHandler;
    private final MapStructPromotionMapper mapper;

    public PromotionController(PromotionCommandHandler commandHandler, MapStructPromotionMapper mapper) {
        this.commandHandler = commandHandler;
        this.mapper = mapper;
    }

    @PostMapping
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity create(
            @RequestBody PromotionCreation request
    ) {
        Promotion promotion = this.commandHandler.create(SecurityUtils.currentAccountId(), request);
        CompletePromotion complete = this.mapper.toComplete(promotion);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(complete.id())
                .toUri();

        Link applyLink = linkTo(
                methodOn(PromotionController.class).apply(complete.id(), null))
                .withRel("applyProducts");
        EntityModel<CompletePromotion> resource = EntityModel.of(complete);
        resource.add(applyLink);

        return ResponseEntity.created(location).body(resource);
    }

    @PostMapping("/{promotionId}/apply")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity apply(
            @PathVariable String promotionId,
            @RequestBody List<String> products
    ){
        this.commandHandler.apply(SecurityUtils.currentAccountId(), promotionId, products);
        return ResponseEntity.noContent().build();
    }
}
