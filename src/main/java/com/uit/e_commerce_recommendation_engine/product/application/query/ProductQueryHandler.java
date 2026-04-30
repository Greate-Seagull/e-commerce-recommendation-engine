package com.uit.e_commerce_recommendation_engine.product.application.query;

import com.uit.e_commerce_recommendation_engine.product.application.command.ProductVectorRepository;
import com.uit.e_commerce_recommendation_engine.product.application.port.ProductRepository;
import com.uit.e_commerce_recommendation_engine.product.domain.Product;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.projection.JpaProductProjection;
import com.uit.e_commerce_recommendation_engine.checkout.application.query.JpaCheckoutProjection;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.SummarizedProduct;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class ProductQueryHandler {
    private final ProductRepository repo;
    private final ProductVectorRepository vector;
    private final JpaProductProjection productPro;
    private final JpaCheckoutProjection orderPro;

    public ProductQueryHandler(
            ProductRepository repo,
            ProductVectorRepository vector,
            JpaProductProjection productPro,
            JpaCheckoutProjection orderPro
    ) {
        this.repo = repo;
        this.vector = vector;
        this.productPro = productPro;
        this.orderPro = orderPro;
    }

    public Page<SummarizedProduct> getSimilar(Optional<String> accountId, String productId, Pageable pageable) {
        List<String> boughtProducts = List.of();
        if (accountId.isPresent())
            boughtProducts = this.orderPro.getManyBoughtByAccountId(accountId.get());

        Product product = this.repo.getById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product does not exist"));

        SimilarProductQuery query = SimilarProductQuery.Builder()
                .exclude(boughtProducts)
                .build();
        List<String> productIds = this.vector.getSimilar(product, pageable, query);
        return this.productPro.getManySummarizedByIdIn(productIds, pageable);
    }
}