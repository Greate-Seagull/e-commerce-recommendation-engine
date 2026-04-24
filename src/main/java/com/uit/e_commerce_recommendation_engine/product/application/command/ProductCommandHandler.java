package com.uit.e_commerce_recommendation_engine.product.application.command;

import com.uit.e_commerce_recommendation_engine.account.application.port.AccountRepository;
import com.uit.e_commerce_recommendation_engine.product.application.port.ProductRepository;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.ProductCreation;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.ProductModification;
import com.uit.e_commerce_recommendation_engine.product.domain.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductCommandHandler {
    private final ProductRepository productRepo;
    private final AccountRepository accountRepo;

    public ProductCommandHandler(ProductRepository productRepo, AccountRepository accountRepo) {
        this.productRepo = productRepo;
        this.accountRepo = accountRepo;
    }

    public Product submit(String accountId, ProductCreation command) {
        boolean exists = this.accountRepo.existById(accountId);
        if(!exists)
            throw new IllegalArgumentException("Account does not exist");

        Product product = Product.create(command, accountId);
        this.productRepo.save(product);
        return product;
    }

    public Product update(String accountId, String productId, ProductModification command) {
        boolean exists = this.accountRepo.existById(accountId);
        if(!exists)
            throw new IllegalArgumentException("Account does not exist");

        Product product = this.productRepo.getById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product does not exist"));

        product.update(command, accountId);
        this.productRepo.save(product);

        return product;
    }
}
