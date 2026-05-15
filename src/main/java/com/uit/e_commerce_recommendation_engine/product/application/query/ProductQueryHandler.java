package com.uit.e_commerce_recommendation_engine.product.application.query;

import com.uit.e_commerce_recommendation_engine.checkout.infrastructure.projection.JpaCheckoutProjection;
import com.uit.e_commerce_recommendation_engine.product.application.port.ProductRepository;
import com.uit.e_commerce_recommendation_engine.product.application.port.ProductVectorRepository;
import com.uit.e_commerce_recommendation_engine.product.domain.Product;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.projection.JpaProductProjection;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.projection.JpaRecommendationProjection;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.vector.JpaRecommendation;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.JpaSummarizedProduct;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class ProductQueryHandler {
    private final ProductRepository repo;
    private final ProductVectorRepository vector;
    private final JpaProductProjection productPro;
    private final JpaCheckoutProjection orderPro;
    private final JpaRecommendationProjection recPro;

    public ProductQueryHandler(
            ProductRepository repo,
            ProductVectorRepository vector,
            JpaProductProjection productPro,
            JpaCheckoutProjection orderPro,
            JpaRecommendationProjection recPro
    ) {
        this.repo = repo;
        this.vector = vector;
        this.productPro = productPro;
        this.orderPro = orderPro;
        this.recPro = recPro;
    }

    public Page<JpaSummarizedProduct> getSimilar(Optional<String> accountId, String productId, Pageable pageable) {
        List<String> boughtProducts = new ArrayList<>();
        accountId.ifPresent(id -> boughtProducts.addAll(this.orderPro.getManyBoughtByAccountId(id)));

        Product product = this.repo.getById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product does not exist"));

        SimilarProductQuery query = SimilarProductQuery.Builder()
                .exclude(boughtProducts)
                .build();
        List<String> productIds = this.vector.getSimilar(product, pageable, query);
        return this.productPro.getManySummarizedByIdIn(productIds, pageable);
    }

    public List<JpaSummarizedProduct> discover(Optional<String> accountId, Pageable pageable) {
        List<String> recommendedIds = List.of();
        List<JpaSummarizedProduct> recommendedProducts = new ArrayList<>();
        if (accountId.isPresent()){
            recommendedIds = this.recPro.findByAccountId(accountId.get(), pageable).stream()
                    .map(JpaRecommendation::getProductId)
                    .toList();
            recommendedProducts.addAll(this.productPro
                    .getManySummarizedByIdIn(recommendedIds, pageable)
                    .toList());
        }

        int remaining = pageable.getPageSize() - recommendedIds.size();
        if (remaining > 0) {
            List<String> excluded = new ArrayList<>();
            accountId.ifPresent(id -> excluded.addAll(this.orderPro.getManyBoughtByAccountId(id)));
            excluded.addAll(recommendedIds);
            // This line exists because JPA/SpringData is going to pass null if the list is empty
            // This should be handled by one of JPA/SpringData implementations
            if (excluded.isEmpty())
                excluded.add("EMPTY");

            var remainingPageable = PageRequest.ofSize(remaining);
            recommendedProducts.addAll(this.productPro
                    .getManyRandomSummarizedByExcluding(excluded, remainingPageable)
                    .toList());
        }

        return recommendedProducts;
    }
}