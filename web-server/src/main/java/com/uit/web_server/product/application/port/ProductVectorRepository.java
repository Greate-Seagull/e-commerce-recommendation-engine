package com.uit.web_server.product.application.port;

import com.uit.web_server.product.domain.Product;
import com.uit.web_server.product.domain.VectorizedProductMaterial;
import com.uit.web_server.product.infrastructure.projection.core.collaborative_filtered.SimilarProductQuery;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProductVectorRepository {
    void ingest(Product product);

    void delete(String id);

    List<String> getSimilar(Product product, Pageable pageable, SimilarProductQuery filter);

    void ingestAll(List<VectorizedProductMaterial> materials);
}
