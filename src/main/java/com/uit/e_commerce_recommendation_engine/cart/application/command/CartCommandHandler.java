package com.uit.e_commerce_recommendation_engine.cart.application.command;

import com.uit.e_commerce_recommendation_engine.cart.application.port.CartRepository;
import com.uit.e_commerce_recommendation_engine.cart.domain.Cart;
import com.uit.e_commerce_recommendation_engine.cart.presentation.view.CompleteLineItem;
import com.uit.e_commerce_recommendation_engine.cart.presentation.view.LineItemModification;
import com.uit.e_commerce_recommendation_engine.product.application.port.ProductRepository;
import com.uit.e_commerce_recommendation_engine.promotion.application.port.PromotionRepository;
import com.uit.e_commerce_recommendation_engine.web.AppException;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
//@Transactional
public class CartCommandHandler {
    private final CartRepository cartRepo;
    private final ProductRepository productRepo;
    private final PromotionRepository promotionRepo;

    public CartCommandHandler(CartRepository cartRepo, ProductRepository productRepo, PromotionRepository promotionRepo) {
        this.cartRepo = cartRepo;
        this.productRepo = productRepo;
        this.promotionRepo = promotionRepo;
    }

    public Cart add(String accountId, CompleteLineItem request) {
        this.productRepo.getById(request.productId())
                .orElseThrow(() -> new AppException("Product does not exist"));

        if (request.promotionId() != null)
            this.promotionRepo.getById(request.promotionId())
                    .orElseThrow(() -> new AppException("Promotion does not exist"));

        Cart cart = this.cartRepo.getByAccount(accountId);
        cart.add(request);
        this.cartRepo.save(cart);
        return cart;
    }

    public void remove(String accountId, String productId) {
        this.cartRepo.remove(accountId, productId);
    }

    public Cart change(String accountId, List<LineItemModification> request) {
        for (var item : request)
            if (item.isPromotionPresent())
                this.promotionRepo.getById(item.getPromotionId())
                        .orElseThrow(() -> new AppException(String.format("Promotion does not exist for product %s", item.getProductId())));

        Cart cart = this.cartRepo.getByAccount(accountId);
        cart.change(request);
        this.cartRepo.save(cart);
        return cart;
    }

    public Cart get(String accountId) {
        return this.cartRepo.getByAccount(accountId);
    }
}
