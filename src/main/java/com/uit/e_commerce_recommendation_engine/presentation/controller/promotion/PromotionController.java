package com.uit.e_commerce_recommendation_engine.presentation.controller.promotion;

import com.uit.e_commerce_recommendation_engine.presentation.controller.product.CurrentAccount;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/promotions")
public class PromotionController {
    private final PromotionCommandHandler commandHandler;

    public PromotionController(PromotionCommandHandler commandHandler) {
        this.commandHandler = commandHandler;
    }

    @PostMapping
    public ResponseEntity create(@CurrentAccount String accountId, @RequestBody PromotionCreation request) {
        this.commandHandler.create(accountId, request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/promotions/{promotionId}/apply")
    public ResponseEntity apply(
            @CurrentAccount String accountId,
            @PathVariable String promotionId,
            @RequestBody List<String> products
    ){
        this.commandHandler.apply(accountId, promotionId, products);
        return ResponseEntity.noContent().build();
    }
}
