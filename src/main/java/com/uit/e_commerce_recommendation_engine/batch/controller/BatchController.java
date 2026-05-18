package com.uit.e_commerce_recommendation_engine.batch.controller;

import com.uit.e_commerce_recommendation_engine.batch.domain.JobNames;
import com.uit.e_commerce_recommendation_engine.product.application.command.ProductCommandHandler;
import com.uit.e_commerce_recommendation_engine.utils.custom.Result;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.batch.core.configuration.JobRegistry;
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

import java.util.Arrays;

@RestController
@RequestMapping("/batch")
@Slf4j
public class BatchController {
    private final JobOperator jobOperator;
    private final JobRegistry jobRegistry;

    private final ProductCommandHandler productCommandHandler;

    public BatchController(
            @Qualifier("myAsyncJobOperator") JobOperator jobOperator,
            JobRegistry jobRegistry,
            ProductCommandHandler productCommandHandler
    ) {
        this.jobOperator = jobOperator;
        this.jobRegistry = jobRegistry;
        this.productCommandHandler = productCommandHandler;
    }

    @PostMapping("/surrogate-ids/sync")
    public ResponseEntity syncSurrogateIds() throws JobInstanceAlreadyCompleteException, InvalidJobParametersException, JobExecutionAlreadyRunningException, JobRestartException {
        var result = this.getJobs(JobNames.SYNC_SURROGATE_ACCOUNT_IDS.getJobName(), JobNames.SYNC_SURROGATE_PRODUCT_IDS.getJobName());
        if (!result.getFailures().isEmpty())
            throw new RuntimeException(result.composeErrorMessage());

        JobParameters params = new JobParametersBuilder()
                .addLong("timestamp", System.currentTimeMillis())
                .toJobParameters();

        for (Job job : result.getSuccesses()) {
            this.jobOperator.start(job, params);
        }

        return ResponseEntity.accepted().build();
    }

    private @NonNull Job getJob(String name) {
        final Job asyncSurrogateAccountId = jobRegistry.getJob(name);
        if (asyncSurrogateAccountId == null)
            throw new RuntimeException(String.format("Job %s does not exist", name));
        return asyncSurrogateAccountId;
    }

    private @NonNull Result<Job> getJobs(String... names) {
        Result<Job> result = new Result<>();
        Arrays.stream(names).forEach(name -> {
            var job = jobRegistry.getJob(name);
            if (job == null) {
                result.fail(String.format("Job %s does not exist", name));
                return;
            }
            result.succeed(job);
        });
        return result;
    }

    @PostMapping("/checkouts/materialize")
    public ResponseEntity materialize() throws JobInstanceAlreadyCompleteException, InvalidJobParametersException, JobExecutionAlreadyRunningException, JobRestartException {
        final var job = this.getJob(JobNames.MATERIALIZE_CHECKOUTS.getJobName());

        JobParameters params = new JobParametersBuilder()
                .addLong("timestamp", System.currentTimeMillis())
                .toJobParameters();

        this.jobOperator.start(job, params);

        return ResponseEntity.accepted().build();
    }

    @PostMapping("/products/recommendations/recompute")
    public ResponseEntity recompute() {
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
        final var job = this.getJob(JobNames.HYDRATE_RECOMMENDATIONS.getJobName());

        JobParameters params = new JobParametersBuilder()
                .addLong("timestamp", System.currentTimeMillis())
                .toJobParameters();

        this.jobOperator.start(job, params);

        return ResponseEntity.accepted().build();
    }

    @PostMapping("products/recommendations/refresh")
    public ResponseEntity refresh() throws JobInstanceAlreadyCompleteException, InvalidJobParametersException, JobExecutionAlreadyRunningException, JobRestartException {
        final var job = this.getJob(JobNames.REFRESH_RECOMMENDATIONS.getJobName());
        JobParameters params = new JobParametersBuilder()
                .addLong("timestamp", System.currentTimeMillis())
                .toJobParameters();

        this.jobOperator.start(job, params);

        return ResponseEntity.accepted().build();
    }

    @PostMapping("products/vectorize")
    public ResponseEntity vectorize() throws JobInstanceAlreadyCompleteException, InvalidJobParametersException, JobExecutionAlreadyRunningException, JobRestartException {
        final var job = this.getJob(JobNames.VECTORIZE_PRODUCTS.getJobName());
        JobParameters params = new JobParametersBuilder()
                .addLong("timestamp", System.currentTimeMillis())
                .toJobParameters();

        this.jobOperator.start(job, params);

        return ResponseEntity.accepted().build();
    }
}
