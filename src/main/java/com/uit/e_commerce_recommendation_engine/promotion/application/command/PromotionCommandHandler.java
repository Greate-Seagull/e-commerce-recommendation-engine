package com.uit.e_commerce_recommendation_engine.promotion.application.command;

import com.uit.e_commerce_recommendation_engine.account.application.port.AccountRepository;
import com.uit.e_commerce_recommendation_engine.product.application.port.ProductRepository;
import com.uit.e_commerce_recommendation_engine.product.domain.Product;
import com.uit.e_commerce_recommendation_engine.promotion.application.port.PromotionRepository;
import com.uit.e_commerce_recommendation_engine.promotion.domain.Promotion;
import com.uit.e_commerce_recommendation_engine.promotion.presentation.view.PromotionCreation;
import com.uit.e_commerce_recommendation_engine.web.AppException;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PromotionCommandHandler {
    private final PromotionRepository promotionRepo;
    private final ProductRepository productRepo;
    private final AccountRepository accountRepo;

    public PromotionCommandHandler(PromotionRepository repo, ProductRepository productRepo, AccountRepository accountRepo) {
        this.promotionRepo = repo;
        this.productRepo = productRepo;
        this.accountRepo = accountRepo;
    }

    public Promotion create(String accountId, PromotionCreation request) {
        boolean exists = this.accountRepo.existById(accountId);
        if (!exists)
            throw new AppException("Account does not exist");

        Promotion promotion = Promotion.create(request, accountId);
        this.promotionRepo.save(promotion);
        return promotion;
    }

    public void apply(String accountId, String promotionId, List<String> productIds) {
        boolean exists = this.accountRepo.existById(accountId);
        if (!exists)
            throw new AppException("Account does not exist");

        Promotion promotion = this.promotionRepo.getById(promotionId)
                .orElseThrow(() -> new AppException("Promotion does not exist"));

        List<Product> products = this.productRepo.getManyById(productIds);

        promotion.apply(products, accountId);

        this.promotionRepo.save(promotion);
    }
}
