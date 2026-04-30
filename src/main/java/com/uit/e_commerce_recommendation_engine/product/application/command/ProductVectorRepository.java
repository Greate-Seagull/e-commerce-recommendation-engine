package com.uit.e_commerce_recommendation_engine.product.application.command;

import com.uit.e_commerce_recommendation_engine.product.domain.Product;
import com.uit.e_commerce_recommendation_engine.product.application.query.SimilarProductQuery;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProductVectorRepository {
    void ingest(Product product);

    void delete(String id);

    List<String> getSimilar(Product product, Pageable pageable, SimilarProductQuery filter);
}
