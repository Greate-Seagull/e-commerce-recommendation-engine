package com.uit.e_commerce_recommendation_engine.product.application.query;

import com.uit.e_commerce_recommendation_engine.product.application.port.FeedAggregator;
import com.uit.e_commerce_recommendation_engine.product.application.port.ProductProjection;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.MinimalProduct;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.SummarizedProduct;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.cursor.DiscoveryResponse;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.cursor.MultiTenantCursor;
import com.uit.e_commerce_recommendation_engine.utils.merger.IdSupplier;
import com.uit.e_commerce_recommendation_engine.utils.serialization.CodecService;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Optional;

@Component
public class ProductQueryHandler {
    private final CodecService codecService;
    private final FeedAggregator<MinimalProduct> feeder;
    private final ProductProjection projection;

    public ProductQueryHandler(
            CodecService codecService,
            FeedAggregator<MinimalProduct> feeder,
            ProductProjection projection
    ) {
        this.codecService = codecService;
        this.feeder = feeder;
        this.projection = projection;
    }

    public DiscoveryResponse<SummarizedProduct> discover(Optional<String> accountId, String rawCursor, int pageSize) throws IOException {
        var decodedCursor = this.codecService.decode(rawCursor, MultiTenantCursor.class);
        var aggregatedFeeds = this.feeder.aggregate(accountId, decodedCursor, pageSize);
        var enrichedProducts = this.projection.getSummarizedIn(aggregatedFeeds.result().stream()
                .map(IdSupplier::getId)
                .toList()
        );
        var encodedCursor = this.codecService.encode(aggregatedFeeds.cursor());
        return DiscoveryResponse.from(enrichedProducts, encodedCursor);
    }
}