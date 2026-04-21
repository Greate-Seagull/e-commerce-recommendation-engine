package com.uit.e_commerce_recommendation_engine.presentation.controller.promotion;

import com.uit.e_commerce_recommendation_engine.presentation.controller.product.Product;
import com.uit.e_commerce_recommendation_engine.presentation.controller.product.ProductRepository;

import java.util.List;

public class PromotionCommandHandler {
    private final PromotionRepository promotionRepo;
    private final ProductRepository productRepo;

    public PromotionCommandHandler(PromotionRepository repo, ProductRepository productRepo) {
        this.promotionRepo = repo;
        this.productRepo = productRepo;
    }

    public void create(String accountId, PromotionCreation request) {
        Promotion promotion = Promotion.create(request, accountId);
        this.promotionRepo.save(promotion);
    }

    public void apply(String accountId, String promotionId, List<String> productIds) {
        Promotion promotion = this.promotionRepo.getById(promotionId)
                .orElseThrow(() -> new IllegalArgumentException("Promotion does not exist"));

        List<Product> products = this.productRepo.getManyById(productIds);

        if (!promotion.isOwnedBy(accountId))
            throw new IllegalArgumentException("Promotion is owned by another account");

        for (Product product : products) {
            if (!product.isOwnedBy(accountId))
                throw new IllegalArgumentException("Product is owned by another account");
        }

        this.promotionRepo.apply(promotionId, productIds);
    }
}
