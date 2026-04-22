package com.uit.e_commerce_recommendation_engine.presentation.controller.cart;

import com.uit.e_commerce_recommendation_engine.presentation.controller.product.Product;
import com.uit.e_commerce_recommendation_engine.presentation.controller.product.ProductRepository;
import com.uit.e_commerce_recommendation_engine.presentation.controller.promotion.Promotion;
import com.uit.e_commerce_recommendation_engine.presentation.controller.promotion.PromotionRepository;

public class CartCommandHandler {
    private final CartRepository cartRepo;
    private final ProductRepository productRepo;
    private final PromotionRepository promotionRepo;

    public CartCommandHandler(CartRepository cartRepo, ProductRepository productRepo, PromotionRepository promotionRepo) {
        this.cartRepo = cartRepo;
        this.productRepo = productRepo;
        this.promotionRepo = promotionRepo;
    }

    public void add(String accountId, Lineitem request) {
        Product product = this.productRepo.getById(request.productId())
                .orElseThrow(() -> new RuntimeException("Product does not exist"));
        Promotion promotion = null;
        if (request.promotionId() != null)
            promotion = this.promotionRepo.getById(request.promotionId())
                    .orElseThrow(() -> new RuntimeException("Promotion does not exist"));
        Cart cart = this.cartRepo.getByAccount(accountId)
                .orElse(Cart.create(product, promotion, request, accountId));

        this.cartRepo.save(cart);
    }
}
