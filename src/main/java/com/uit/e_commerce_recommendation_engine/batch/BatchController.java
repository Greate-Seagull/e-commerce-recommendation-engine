package com.uit.e_commerce_recommendation_engine.batch;

import com.uit.e_commerce_recommendation_engine.product.application.command.ProductCommandHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.parameters.InvalidJobParametersException;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.launch.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.launch.JobRestartException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/batch")
@Slf4j
public class BatchController {
    private final JobOperator jobOperator;
    private final Job checkoutMaterialize;
    private final Job syncSurrogateAccountIds;
    private final Job syncSurrogateProductIds;
    private final Job hydrateRecommendations;
    private final Job refreshRecommendations;
    private final Job vectorizeProducts;

    private final ProductCommandHandler productCommandHandler;

    public BatchController(
            @Qualifier("myAsyncJobOperator") JobOperator jobOperator,
            @Qualifier("checkoutMaterializeJob") Job checkoutMaterialize,
            @Qualifier("syncSurrogateAccountIdsJob") Job syncSurrogateAccountIds,
            @Qualifier("syncSurrogateProductIdsJob") Job syncSurrogateProductIds,
            @Qualifier("hydrateRecommendationsJob") Job hydrateRecommendations,
            @Qualifier("refreshRecommendationsJob") Job refreshRecommendations,
            @Qualifier("vectorizeProductsJob") Job vectorizeProducts,
            ProductCommandHandler productCommandHandler
    ) {
        this.jobOperator = jobOperator;
        this.checkoutMaterialize = checkoutMaterialize;
        this.syncSurrogateAccountIds = syncSurrogateAccountIds;
        this.syncSurrogateProductIds = syncSurrogateProductIds;
        this.hydrateRecommendations = hydrateRecommendations;
        this.refreshRecommendations = refreshRecommendations;
        this.vectorizeProducts = vectorizeProducts;
        this.productCommandHandler = productCommandHandler;
    }

    @PostMapping("/surrogate-ids/sync")
    public ResponseEntity syncSurrogateIds() throws JobInstanceAlreadyCompleteException, InvalidJobParametersException, JobExecutionAlreadyRunningException, JobRestartException {
        JobParameters params = new JobParametersBuilder()
                .addLong("timestamp", System.currentTimeMillis())
                .toJobParameters();

        this.jobOperator.start(syncSurrogateAccountIds, params);
        this.jobOperator.start(syncSurrogateProductIds, params);

        return ResponseEntity.accepted().build();
    }

    @PostMapping("/checkouts/materialize")
    public ResponseEntity materialize() throws JobInstanceAlreadyCompleteException, InvalidJobParametersException, JobExecutionAlreadyRunningException, JobRestartException {
        JobParameters params = new JobParametersBuilder()
                .addLong("timestamp", System.currentTimeMillis())
                .toJobParameters();

        this.jobOperator.start(checkoutMaterialize, params);

        return ResponseEntity.accepted().build();
    }

    @PostMapping("/products/recommendations/recompute")
    public ResponseEntity recompute(){
//        this.invokeSparkMaster(args);
        this.productCommandHandler.buildRecommendations();
        return ResponseEntity.accepted().build();
    }

//    private void invokeSparkMaster(RecommendationArgs args) {
//        Map<String, String> sparkProperties = new HashMap<>();
//        sparkProperties.put("spark.master", this.appConfig.recommendation().sparkUrl());
//        sparkProperties.put("spark.jars", this.appConfig.recommendation().jarPath());
//        sparkProperties.put("spark.app.name", "recommendations");
//
//        // DB_URL, DB_USERNAME... → spark.executorEnv.DB_URL...
//        args.getEnvArgs().forEach((key, value) ->
//                sparkProperties.put("spark.executorEnv." + key, value)
//        );
//
//        Map<String, Object> body = new HashMap<>();
//        body.put("action", "CreateSubmissionRequest");
//        body.put("mainClass", "com.uit.main");
//        body.put("appResource", this.appConfig.recommendation().jarPath());
//        body.put("appArgs", args.getCliArgs());
//        body.put("sparkProperties", sparkProperties);
//        body.put("clientSparkVersion", "4.1.1");
//
//        restClient.post()
//                .uri(this.appConfig.recommendation().sparkUrl())
//                .contentType(MediaType.APPLICATION_JSON)
//                .body(body)
//                .retrieve()
//                .toEntity(String.class);
//    }

    @PostMapping("/products/recommendations/hydrate")
    public ResponseEntity hydrate() throws JobInstanceAlreadyCompleteException, InvalidJobParametersException, JobExecutionAlreadyRunningException, JobRestartException {
        JobParameters params = new JobParametersBuilder()
                .addLong("timestamp", System.currentTimeMillis())
                .toJobParameters();

        this.jobOperator.start(hydrateRecommendations, params);

        return ResponseEntity.accepted().build();
    }

    @PostMapping("products/recommendations/refresh")
    public ResponseEntity refresh() throws JobInstanceAlreadyCompleteException, InvalidJobParametersException, JobExecutionAlreadyRunningException, JobRestartException {
        JobParameters params = new JobParametersBuilder()
                .addLong("timestamp", System.currentTimeMillis())
                .toJobParameters();

        this.jobOperator.start(refreshRecommendations, params);

        return ResponseEntity.accepted().build();
    }

    @PostMapping("products/vectorize")
    public ResponseEntity vectorize () throws JobInstanceAlreadyCompleteException, InvalidJobParametersException, JobExecutionAlreadyRunningException, JobRestartException {
        JobParameters params = new JobParametersBuilder()
                .addLong("timestamp", System.currentTimeMillis())
                .toJobParameters();

        this.jobOperator.start(vectorizeProducts, params);

        return ResponseEntity.accepted().build();
    }
}
