package com.uit.e_commerce_recommendation_engine.product.application.query;

import com.uit.e_commerce_recommendation_engine.product.application.port.Recommender;
import com.uit.e_commerce_recommendation_engine.product.application.query.best_seller.BestSellersRecommender;
import com.uit.e_commerce_recommendation_engine.product.application.query.collaborative_filtered.CollaborativeRecommender;
import com.uit.e_commerce_recommendation_engine.product.application.query.content_filtered.ContentRecommender;
import com.uit.e_commerce_recommendation_engine.product.application.query.cursor_based.CompositeCursor;
import com.uit.e_commerce_recommendation_engine.product.application.query.hot_sale.HotSalesRecommender;
import com.uit.e_commerce_recommendation_engine.product.application.query.merger.Interleaver;
import com.uit.e_commerce_recommendation_engine.product.application.query.random_chosen.FallbackService;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.utility.CodecService;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.DiscoveryResponse;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.JpaSummarizedProduct;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.*;

@Component
public class ProductQueryHandler {
    private final CodecService codecService;
    private final ApplicationContext context;
    private final FallbackService fallback;

    public ProductQueryHandler(
            CodecService codecService, ApplicationContext context, FallbackService fallback
    ) {
        this.codecService = codecService;
        this.context = context;
        this.fallback = fallback;
    }

    public DiscoveryResponse<? extends JpaSummarizedProduct> discover(Optional<String> accountId, String encodedCursor, int pageSize) throws IOException {
        System.out.println(encodedCursor);
        var cursor = this.codecService.decode(encodedCursor, CompositeCursor.class);
        var recommenders = this.retrieve(accountId, cursor, pageSize);
        var interleaver = cursor.map(guide -> new Interleaver(guide.getSeenIds())).orElseGet(Interleaver::new);
        var merged = interleaver.interleave(recommenders.stream()
                .map(Recommender::getItems)
                .toList(), pageSize);
        var complemented = this.complement(merged, pageSize);
        var updatedCursor = new CompositeCursor(recommenders, interleaver.getSeenIds());
        var encoded = this.codecService.encode(updatedCursor);
        return DiscoveryResponse.from(complemented, encoded);
    }

    private List<JpaSummarizedProduct> complement(List<JpaSummarizedProduct> merged, int pageSize) {
        int remaining = pageSize - merged.size();
        if (remaining <= 0)
            return merged;

        List<JpaSummarizedProduct> complemented = new ArrayList<>(merged);
        complemented.addAll(this.fallback.complement(remaining));
        return complemented;
    }

    private List<Recommender<JpaSummarizedProduct>> retrieve(
            Optional<String> accountId,
            final Optional<CompositeCursor> cursor,
            final int pageSize
    ) {
        if (pageSize <= 0)
            return List.of();

        List<Recommender<JpaSummarizedProduct>> recommenders = List.of(
                this.context.getBean(BestSellersRecommender.class),
                this.context.getBean(HotSalesRecommender.class),
                this.context.getBean(ContentRecommender.class),
                this.context.getBean(CollaborativeRecommender.class)
        );

        int total_weight = recommenders.stream()
                .mapToInt(Recommender::getWeight)
                .sum();
        float sizePerWeight = 1.0f * pageSize / total_weight;

        if (total_weight <= 0)
            return List.of();

        recommenders.parallelStream().forEach(r -> r.load(accountId, cursor, sizePerWeight));

        return recommenders;
    }
}