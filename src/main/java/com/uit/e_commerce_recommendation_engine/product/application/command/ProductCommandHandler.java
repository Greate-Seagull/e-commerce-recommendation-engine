package com.uit.e_commerce_recommendation_engine.product.application.command;

import com.uit.e_commerce_recommendation_engine.account.application.port.AccountRepository;
import com.uit.e_commerce_recommendation_engine.checkout.application.port.CheckoutRepository;
import com.uit.e_commerce_recommendation_engine.checkout.domain.Checkout;
import com.uit.e_commerce_recommendation_engine.messaging.port.InAppEventPublisher;
import com.uit.e_commerce_recommendation_engine.product.application.port.ProductRepository;
import com.uit.e_commerce_recommendation_engine.product.application.port.ProductVectorRepository;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.persistence.JpaRecommendationRepository;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.vector.CF4JCollaborativeFilterer;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.vector.JpaRecommendation;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.ProductCreation;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.ProductModification;
import com.uit.e_commerce_recommendation_engine.product.domain.Product;
import jakarta.transaction.Transactional;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Transactional
public class ProductCommandHandler {
    private final ProductRepository productRepo;
    private final AccountRepository accountRepo;
    private final InAppEventPublisher publisher;
    private final ProductVectorRepository vectorRepo;
    private final CF4JCollaborativeFilterer filterer;
    private final CheckoutRepository checkoutRepo;
    private final JpaRecommendationRepository recommendationRepo;

    public ProductCommandHandler(
            ProductRepository productRepo,
            AccountRepository accountRepo,
            InAppEventPublisher publisher,
            ProductVectorRepository vectorRepo,
            CF4JCollaborativeFilterer filterer,
            CheckoutRepository checkoutRepo,
            JpaRecommendationRepository recommendationRepo
    ) {
        this.productRepo = productRepo;
        this.accountRepo = accountRepo;
        this.publisher = publisher;
        this.vectorRepo = vectorRepo;
        this.filterer = filterer;
        this.checkoutRepo = checkoutRepo;
        this.recommendationRepo = recommendationRepo;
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

    public void buildRecommendations() {
        List<Checkout> checkouts = this.checkoutRepo.getAll();
        List<JpaRecommendation> recommendations = this.filterer.build(checkouts);
        this.recommendationRepo.saveAll(recommendations);
    }
}
