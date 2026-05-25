package com.uit.e_commerce_recommendation_engine.product.infrastructure.vector;

import com.uit.e_commerce_recommendation_engine.product.application.port.ProductVectorRepository;
import com.uit.e_commerce_recommendation_engine.product.domain.Product;
import com.uit.e_commerce_recommendation_engine.product.domain.VectorizedProductMaterial;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.projection.core.collaborative_filtered.SimilarProductQuery;
import org.jspecify.annotations.NonNull;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SpringAIProductVectorRepository implements ProductVectorRepository {
    private final String SEARCH_FACTOR = "product_id";

    private final TokenTextSplitter splitter;
    private final VectorStore vectorStore;

    public SpringAIProductVectorRepository(TokenTextSplitter splitter, VectorStore vectorStore) {
        this.splitter = splitter;
        this.vectorStore = vectorStore;
    }

    @Override
    public void ingest(Product product) {
        var transformed = this.transform(product);
        this.vectorStore.add(transformed);
    }

    @Override
    public void delete(String id) {
        Filter.Expression filter = new FilterExpressionBuilder()
                .eq(SEARCH_FACTOR, id)
                .build();
        this.vectorStore.delete(filter);
    }

    @Override
    public List<String> getSimilar(Product product, Pageable pageable, SimilarProductQuery query) {
        var searchBuilder = SearchRequest.builder()
                .query(product.getName())
//                .similarityThreshold(0.7)
                .topK(pageable.getPageSize());

        var filter = translate(query);
        if (filter != null)
            searchBuilder.filterExpression(filter);

        var search = searchBuilder.build();
        List<Document> result = this.vectorStore.similaritySearch(search);
        return result.stream()
                .map(doc -> doc.getMetadata().get(SEARCH_FACTOR).toString())
                .toList();
    }

    @Override
    public void ingestAll(List<VectorizedProductMaterial> materials) {
        List<Document> documents = materials.stream()
                .map(this::transformToDocument)
                .toList();
        List<Document> vectors = this.splitter.apply(documents);
        this.vectorStore.add(vectors);
    }

    private Filter.Expression translate(SimilarProductQuery query) {
        if (query == null)
            return null;

        var builder = new FilterExpressionBuilder();
        FilterExpressionBuilder.Op operations = null;
        if (!query.excluded().isEmpty())
            // Use array for the varargs version of method because the list version of it has a bug
            operations = this.addFilter(builder, operations, builder.nin(SEARCH_FACTOR, query.excluded().toArray()));

        return buildFilter(operations);
//        return String.format(
//                "product_id NOT IN [%s]",
//                query.excluded().stream()
//                        .map(id -> "'" + id + "'")
//                        .collect(Collectors.joining(","))
//        );
    }

    private Filter.Expression buildFilter(FilterExpressionBuilder.Op operations) {
        if (operations == null)
            return null;
        return operations.build();
    }

    private FilterExpressionBuilder.Op addFilter(
            FilterExpressionBuilder builder,
            FilterExpressionBuilder.Op existingOperation,
            FilterExpressionBuilder.Op newOperation
    ) {
        if (existingOperation == null)
            return newOperation;
        return builder.and(existingOperation, newOperation);
    }

    private List<Document> transform(Product product) {
        Document document = transformToDocument(product);
        return this.splitter.split(document);
    }

    private @NonNull Document transformToDocument(Product product) {
        return transformToDocument(product.getId(), product.getName());
    }

    public @NonNull Document transformToDocument(VectorizedProductMaterial material) {
        return transformToDocument(material.id(), material.name());
    }

    public @NonNull Document transformToDocument(String id, String content) {
        return Document.builder()
                .text(content)
                .metadata(SEARCH_FACTOR, id)
                .build();
    }
}
