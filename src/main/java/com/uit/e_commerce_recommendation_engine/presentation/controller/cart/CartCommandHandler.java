package com.uit.e_commerce_recommendation_engine.presentation.controller.cart;

import com.uit.e_commerce_recommendation_engine.presentation.controller.product.ProductRepository;
import com.uit.e_commerce_recommendation_engine.presentation.controller.promotion.PromotionRepository;

import java.util.List;

public class CartCommandHandler {
    private final CartRepository cartRepo;
    private final ProductRepository productRepo;
    private final PromotionRepository promotionRepo;

    public CartCommandHandler(CartRepository cartRepo, ProductRepository productRepo, PromotionRepository promotionRepo) {
        this.cartRepo = cartRepo;
        this.productRepo = productRepo;
        this.promotionRepo = promotionRepo;
    }

    public void add(String accountId, CompleteLineItem request) {
        this.productRepo.getById(request.productId())
                .orElseThrow(() -> new RuntimeException("Product does not exist"));

        if (request.promotionId() != null)
            this.promotionRepo.getById(request.promotionId())
                    .orElseThrow(() -> new RuntimeException("Promotion does not exist"));

        Cart cart = this.cartRepo.getByAccount(accountId);
        cart.add(request);
        this.cartRepo.save(cart);
    }

    public void remove(String accountId, String productId) {
        Cart cart = this.cartRepo.getByAccount(accountId);
        if (!cart.canRemove(productId))
            return;
        this.cartRepo.remove(accountId, productId);
    }

    public Cart change(String accountId, List<LineItemModificationRequest> request) {
        Cart cart = this.cartRepo.getByAccount(accountId);
        cart.change(request);
        this.cartRepo.save(cart);
        return cart;
    }

    public Cart get(String accountId) {
        return this.cartRepo.getByAccount(accountId);
    }
}
