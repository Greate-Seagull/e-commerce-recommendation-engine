package com.uit.web_server.product.infrastructure.persistence.job;

import com.uit.common_models.RecommendationArgs;
import com.uit.web_server.product.infrastructure.client.spark.JarJob;
import com.uit.web_server.product.infrastructure.client.spark.SparkClient;
import com.uit.web_server.utils.custom.AppConfig;
import com.uit.web_server.utils.logging.LogExecution;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class CollaborativeRecMaintainer {
    private final JdbcTemplate jdbcTemplate;
    private final SparkClient sparkClient;
    private final AppConfig appConfig;
    private final DataSourceProperties dataSourceProperties;

    public CollaborativeRecMaintainer(JdbcTemplate jdbcTemplate, SparkClient sparkClient, AppConfig appConfig, DataSourceProperties dataSourceProperties) {
        this.jdbcTemplate = jdbcTemplate;
        this.sparkClient = sparkClient;
        this.appConfig = appConfig;
        this.dataSourceProperties = dataSourceProperties;
    }

    @LogExecution("Denormalize bought items")
    public void denormalizeBoughtItems() {
        this.jdbcTemplate.update(
                """
                            REFRESH MATERIALIZED VIEW flattened_bought_items
                        """
        );
    }

    @LogExecution("Sync surrogate account ids")
    public void syncSurrogateAccountIds() {
        String sql = """
                INSERT INTO surrogate_account_ids (account_id)
                SELECT a.id
                FROM accounts a
                ON CONFLICT (account_id) DO NOTHING
                """;
        jdbcTemplate.update(sql);
    }

    @LogExecution("Sync surrogate product ids")
    public void syncSurrogateProductIds() {
        String sql = """
                INSERT INTO surrogate_product_ids (product_id)
                SELECT p.id
                FROM products p
                ON CONFLICT (product_id) DO NOTHING
                """;
        jdbcTemplate.update(sql);
    }

    @LogExecution("Hydrate recommendations")
    public void hydrateRecommendations() {
        String sql = """
                CALL populate_recommendations();
                """;
        jdbcTemplate.execute(sql);
    }

    @SneakyThrows
    @LogExecution("Build recommendations")
    public void buildRecommendations() {
        var response = this.sparkClient.submit(buildRecArgs(), buildJobSpec());
        if (!response.success()) {
            log.warn("Building recommendations failed unexpectedly");
            return;
        }
        this.sparkClient.waitFor(response.submissionId());
    }

    private JarJob buildJobSpec() {
        return new JarJob(
                this.appConfig.recommendation().jarPath(),
                this.appConfig.recommendation().jarMain(),
                this.appConfig.recommendation().jarName()
        );
    }

    private @NonNull RecommendationArgs buildRecArgs() {
        return new RecommendationArgs(
                new RecommendationArgs.DatabaseArgs(
                        this.appConfig.recommendation().loadTable(),
                        this.appConfig.recommendation().saveTable(),
                        "surrogate_account_id",
                        "surrogate_product_id",
                        "quantity",
                        "score"
                ),
                new RecommendationArgs.DatabaseConnectionArgs(
                        this.dataSourceProperties.getUrl(),
                        this.dataSourceProperties.getUsername(),
                        this.dataSourceProperties.getPassword(),
                        this.dataSourceProperties.getDriverClassName()
                ),
                appConfig.recommendation().topK()
        );
    }

    @Async
    public void buildRecommendationsAsync() {
        this.buildRecommendations();
    }

    @LogExecution("Refresh collaborative recommendations")
    public void refresh() {
        this.syncSurrogateAccountIds();
        this.syncSurrogateProductIds();
        this.denormalizeBoughtItems();
        this.buildRecommendations();
        this.hydrateRecommendations();
    }
}
