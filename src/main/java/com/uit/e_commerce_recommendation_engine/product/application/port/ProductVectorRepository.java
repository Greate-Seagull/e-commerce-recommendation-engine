package com.uit.e_commerce_recommendation_engine.product.application.port;

import com.uit.e_commerce_recommendation_engine.product.domain.Product;
import com.uit.e_commerce_recommendation_engine.product.domain.VectorizedProductMaterial;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.projection.core.collaborative_filtered.SimilarProductQuery;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProductVectorRepository {
    void ingest(Product product);

    void delete(String id);

    List<String> getSimilar(Product product, Pageable pageable, SimilarProductQuery filter);

    void ingestAll(List<VectorizedProductMaterial> materials);
}
