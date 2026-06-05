package com.uit.web_server.product.infrastructure.projection.core;

import com.uit.web_server.product.application.port.FallbackService;
import com.uit.web_server.product.application.port.FeedAggregator;
import com.uit.web_server.product.infrastructure.projection.core.best_seller.BestSellersRecommender;
import com.uit.web_server.product.infrastructure.projection.core.collaborative_filtered.CollaborativeRecommender;
import com.uit.web_server.product.infrastructure.projection.core.content_filtered.ContentRecommender;
import com.uit.web_server.product.infrastructure.projection.core.hot_sale.HotSalesRecommender;
import com.uit.web_server.product.presentation.view.MinimalProduct;
import com.uit.web_server.utils.merger.RoundRobinInterleaver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class ProductFeedConfig {
    @Bean
    public FeedAggregator.FeedContext<MinimalProduct> bestSellerFeed(BestSellersRecommender recommender) {
        return new FeedAggregator.FeedContext<>(
                BestSellersRecommender.class.getSimpleName(), 1, recommender);
    }

    @Bean
    public FeedAggregator.FeedContext<MinimalProduct> hotSaleFeed(HotSalesRecommender recommender) {
        return new FeedAggregator.FeedContext<>(
                HotSalesRecommender.class.getSimpleName(), 1, recommender);
    }

    @Bean
    public FeedAggregator.FeedContext<MinimalProduct> collaborativeFeed(CollaborativeRecommender recommender) {
        return new FeedAggregator.FeedContext<>(
                CollaborativeRecommender.class.getSimpleName(), 1, recommender);
    }

    @Bean
    public FeedAggregator.FeedContext<MinimalProduct> contentFeed(ContentRecommender recommender) {
        return new FeedAggregator.FeedContext<>(
                ContentRecommender.class.getSimpleName(), 1, recommender);
    }

    @Bean
    public FeedAggregator<MinimalProduct> productFeedAggregator(
            List<FeedAggregator.FeedContext<MinimalProduct>> contexts,
            RoundRobinInterleaver interleaver,
            FallbackService<MinimalProduct> fallback
    ) {
        return new FeedAggregator<>(contexts, interleaver, fallback);
    }
}
