package com.uit.e_commerce_recommendation_engine.product.application.command;

import com.uit.common_models.RecommendationArgs;
import com.uit.e_commerce_recommendation_engine.account.application.port.AccountRepository;
import com.uit.e_commerce_recommendation_engine.messaging.port.InAppEventPublisher;
import com.uit.e_commerce_recommendation_engine.product.application.port.ProductRepository;
import com.uit.e_commerce_recommendation_engine.product.application.port.ProductVectorRepository;
import com.uit.e_commerce_recommendation_engine.product.domain.Product;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.ProductCreation;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.ProductModification;
import com.uit.e_commerce_recommendation_engine.utils.custom.AppConfig;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@Transactional
public class ProductCommandHandler {
    private final ProductRepository productRepo;
    private final AccountRepository accountRepo;
    private final InAppEventPublisher publisher;
    private final ProductVectorRepository vectorRepo;

    private final AppConfig appConfig;
    private final DataSourceProperties dataSource;

    public ProductCommandHandler(
            ProductRepository productRepo,
            AccountRepository accountRepo,
            InAppEventPublisher publisher,
            ProductVectorRepository vectorRepo,
            AppConfig appConfig,
            DataSourceProperties dataSource
    ) {
        this.productRepo = productRepo;
        this.accountRepo = accountRepo;
        this.publisher = publisher;
        this.vectorRepo = vectorRepo;
        this.appConfig = appConfig;
        this.dataSource = dataSource;
    }

    public Product submit(String accountId, ProductCreation command) {
        boolean exists = this.accountRepo.existById(accountId);
        if (!exists)
            throw new IllegalArgumentException("Account does not exist");

        Product product = Product.create(command, accountId);
        this.productRepo.save(product);
        this.publisher.publish(product.getEvents());
        return product;
    }

    public Product update(String accountId, String productId, ProductModification command) {
        boolean exists = this.accountRepo.existById(accountId);
        if (!exists)
            throw new IllegalArgumentException("Account does not exist");

        Product product = retrieveProduct(productId);

        product.update(command, accountId);
        this.productRepo.save(product);

        return product;
    }

    public void ingest(String id) {
        Product product;
        product = retrieveProduct(id);
        this.vectorRepo.ingest(product);
    }

    public void remove(String accountId, String productId) {
        var record = this.productRepo.getById(productId);
        if (record.isEmpty())
            return;
        Product product = record.get();
        product.removeBy(accountId);
        this.productRepo.deleteById(productId);
        this.publisher.publish(product.getEvents());
    }

    private @NonNull Product retrieveProduct(String productId) {
        return this.productRepo.getById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product does not exist"));
    }

    public void removeEmbedding(String id) {
        this.vectorRepo.delete(id);
    }

    public int buildRecommendations() {
        var args = buildRecommendationArgs();

        try {
            return this.createSparkProcess(args);
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    private @NonNull RecommendationArgs buildRecommendationArgs() {
        return new RecommendationArgs(
                new RecommendationArgs.DatabaseArgs(
                        this.appConfig.table().interaction(),
                        this.appConfig.table().tempRecommendation(),
                        "surrogate_account_id",
                        "surrogate_product_id",
                        "quantity",
                        "score"
                ),
                new RecommendationArgs.DatabaseConnectionArgs(
//                        this.dataSource.getUrl(),
                        this.appConfig.recommendation().containerDbUrl(),
                        this.dataSource.getUsername(),
                        this.dataSource.getPassword(),
                        this.dataSource.getDriverClassName()
                ),
                10
        );
    }

    private int createSparkProcess(RecommendationArgs args) throws IOException, InterruptedException {
        List<String> command = buildProcessCommand(args);
        ProcessBuilder builder = new ProcessBuilder(command);
        builder.redirectErrorStream(false);
        Process process = builder.start();
        monitorProcess(process);
        int exitCode = process.waitFor();
        if (exitCode != 0) {
            String error = new String(process.getErrorStream().readAllBytes());
            throw new RuntimeException(error);
        }
        return exitCode;
    }

    private @NonNull List<String> buildProcessCommand(RecommendationArgs args) {
        List<String> command = new ArrayList<>(List.of(
                "docker", "exec"
        ));
        args.getEnvArgs().forEach(
                (key, value) -> {
                    command.add("-e");
                    command.add(key + "=" + value);
                }
        );
        command.addAll(List.of(
                this.appConfig.recommendation().containerName(),
                this.appConfig.recommendation().binaryPath(),
                "--class", "com.uit.recommendations_service.main",
                "--master", "local[*]",
                this.appConfig.recommendation().jarPath()
        ));
        command.addAll(args.getCliArgs());
        return command;
    }

    private void monitorProcess(Process process) {
        // không cần đọc stdout
        // đọc stderr
        new Thread(() -> {
            try (var reader = new BufferedReader(
                    new InputStreamReader(process.getErrorStream()))) {
                reader.lines()
                        .filter(this::isImportantSparkLog)
                        .forEach(System.out::println);
                int exitCode = process.waitFor();
                log.info("[spark] Exit code: {}", exitCode);
            } catch (IOException | InterruptedException e) {
                log.error("Error reading stderr", e);
            }
        }).start();
    }

    private boolean isImportantSparkLog(String line) {
        return line.contains("SparkContext: Starting")
                || line.contains("DAGScheduler: Job ")
                || line.contains("DAGScheduler: ResultStage")
                || line.contains("SparkContext: Successfully stopped")
                || line.contains("ERROR")
                || line.contains("WARN");
    }

    public void buildAsyncRecommendations() throws IOException {
        var args = buildRecommendationArgs();
        this.createAsyncSparkProcess(args);
    }

    private void createAsyncSparkProcess(RecommendationArgs args) throws IOException {
        List<String> command = buildProcessCommand(args);
        ProcessBuilder builder = new ProcessBuilder(command);
        builder.redirectErrorStream(false);
        Process process = builder.start();
        monitorProcess(process);
    }
}
