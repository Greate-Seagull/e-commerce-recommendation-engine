package com.uit.e_commerce_recommendation_engine.product.application.command;

import com.uit.e_commerce_recommendation_engine.account.application.port.AccountRepository;
import com.uit.e_commerce_recommendation_engine.messaging.port.InAppEventPublisher;
import com.uit.e_commerce_recommendation_engine.product.application.port.ProductRepository;
import com.uit.e_commerce_recommendation_engine.product.domain.ProductRemoved;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.ProductCreation;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.ProductModification;
import com.uit.e_commerce_recommendation_engine.product.domain.Product;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;

@Component
@Transactional
public class ProductCommandHandler {
    private final ProductRepository productRepo;
    private final AccountRepository accountRepo;
    private final InAppEventPublisher publisher;
    private final ProductVectorRepository vectorRepo;

    public ProductCommandHandler(
            ProductRepository productRepo,
            AccountRepository accountRepo,
            InAppEventPublisher publisher,
            ProductVectorRepository vectorRepo
    ) {
        this.productRepo = productRepo;
        this.accountRepo = accountRepo;
        this.publisher = publisher;
        this.vectorRepo = vectorRepo;
    }

    public Product submit(String accountId, ProductCreation command) {
        boolean exists = this.accountRepo.existById(accountId);
        if(!exists)
            throw new IllegalArgumentException("Account does not exist");

        Product product = Product.create(command, accountId);
        this.productRepo.save(product);
        this.publisher.publish(product.getEvents());
        return product;
    }

    public Product update(String accountId, String productId, ProductModification command) {
        boolean exists = this.accountRepo.existById(accountId);
        if(!exists)
            throw new IllegalArgumentException("Account does not exist");

        Product product = retrieveProduct(productId);

        product.update(command, accountId);
        this.productRepo.save(product);

        return product;
    }

    public void ingest(String id) {
        Product product;
        product = retrieveProduct(id);
        this.vectorRepo.ingest(product);
    }

    public void remove(String accountId, String productId) {
        var record = this.productRepo.getById(productId);
        if (record.isEmpty())
            return;
        Product product = record.get();
        product.removeBy(accountId);
        this.productRepo.deleteById(productId);
        this.publisher.publish(product.getEvents());
    }

    private @NonNull Product retrieveProduct(String productId) {
        return this.productRepo.getById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product does not exist"));
    }

    public void removeEmbedding(String id) {
        this.vectorRepo.delete(id);
    }
}
