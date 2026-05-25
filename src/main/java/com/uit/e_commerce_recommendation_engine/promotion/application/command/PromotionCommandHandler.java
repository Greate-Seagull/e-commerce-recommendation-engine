package com.uit.e_commerce_recommendation_engine.promotion.application.command;

import com.uit.e_commerce_recommendation_engine.account.application.port.AccountRepository;
import com.uit.e_commerce_recommendation_engine.product.application.port.ProductRepository;
import com.uit.e_commerce_recommendation_engine.promotion.application.port.PromotionRepository;
import com.uit.e_commerce_recommendation_engine.promotion.domain.Promotion;
import com.uit.e_commerce_recommendation_engine.promotion.presentation.view.PromotionCreation;
import com.uit.e_commerce_recommendation_engine.promotion.presentation.view.PromotionModification;
import com.uit.e_commerce_recommendation_engine.web.AppException;
import org.jspecify.annotations.NonNull;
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
        this.requireOwnerExisting(accountId);
        this.requireOwnedProducts(accountId, request.applies());
        Promotion promotion = Promotion.create(request, accountId);
        this.promotionRepo.save(promotion);
        return promotion;
    }

    private void requireOwnerExisting(String accountId) {
        boolean exists = this.accountRepo.existById(accountId);
        if (!exists)
            throw new AppException("Account does not exist");
    }

    private void requireOwnedProducts(String accountId, List<String> products) {
        if (products != null &&
                !products.isEmpty() &&
                this.productRepo.existsByIdInAndAccountIdNot(products, accountId)
        )
            throw new AppException("You do not have some products");
    }

    public Promotion update(String accountId, String promotionId, PromotionModification modification) {
        this.requireOwnerExisting(accountId);
        this.requireOwnedProducts(accountId, modification.getApplies());
        Promotion promotion = retrievePromotion(accountId, promotionId);
        promotion.update(modification);
        this.promotionRepo.save(promotion);
        return promotion;
    }

    private @NonNull Promotion retrievePromotion(String accountId, String promotionId) {
        return this.promotionRepo.getById(promotionId, accountId)
                .orElseThrow(() -> new AppException("You do not have this promotion"));
    }

    public void delete(String accountId, String promotionId) {
        this.requireOwnerExisting(accountId);
        Promotion promotion = retrievePromotion(accountId, promotionId);
        promotion.canBeRemoved();
        this.promotionRepo.deleteById(promotionId, accountId);
    }
}
