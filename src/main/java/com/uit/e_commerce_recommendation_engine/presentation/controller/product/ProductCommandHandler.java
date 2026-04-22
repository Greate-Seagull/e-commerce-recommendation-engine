package com.uit.e_commerce_recommendation_engine.presentation.controller.product;

public class ProductCommandHandler {

    private final ProductRepository repo;

    public ProductCommandHandler(ProductRepository repo) {
        this.repo = repo;
    }

    public Product submit(String accountId, ProductCreation command) {
        Product product = Product.create(command, accountId);
        this.repo.save(product);
        return product;
    }

    public Product update(String productId, ProductModification command) {
        Product product = this.repo.getById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product does not exist"));

        product.update(command);
        this.repo.save(product);

        return product;
    }
}
