package com.uit.e_commerce_recommendation_engine.batch.controller;

import com.uit.e_commerce_recommendation_engine.batch.domain.JobNames;
import com.uit.e_commerce_recommendation_engine.batch.infrastructure.AsyncJobManager;
import com.uit.e_commerce_recommendation_engine.product.application.command.ProductCommandHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.job.parameters.InvalidJobParametersException;
import org.springframework.batch.core.launch.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.launch.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.launch.JobRestartException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@RestController
@RequestMapping("/admin/batch")
@Slf4j
public class AdminBatchController {
    private final AsyncJobManager asyncJobManager;

    private final ProductCommandHandler productCommandHandler;

    public AdminBatchController(
            AsyncJobManager asyncJobManager,
            ProductCommandHandler productCommandHandler
    ) {
        this.asyncJobManager = asyncJobManager;
        this.productCommandHandler = productCommandHandler;
    }

    @PostMapping("/accounts/upload")
    public ResponseEntity uploadAccounts(@RequestParam("file") MultipartFile file) throws IOException, JobInstanceAlreadyCompleteException, InvalidJobParametersException, JobExecutionAlreadyRunningException, JobRestartException {
        Path tempFile = Files.createTempFile("account-upload-", ".csv");
        file.transferTo(tempFile);

        this.asyncJobManager.runFileProcessingJob(JobNames.UPLOAD_ACCOUNTS.getJobName(), tempFile.toString());

        return ResponseEntity.accepted().build();
    }

    @PostMapping("/surrogate-ids/sync")
    public ResponseEntity syncSurrogateIds() throws JobInstanceAlreadyCompleteException, InvalidJobParametersException, JobExecutionAlreadyRunningException, JobRestartException {
        this.asyncJobManager.runJobs(
                JobNames.SYNC_SURROGATE_ACCOUNT_IDS.getJobName(),
                JobNames.SYNC_SURROGATE_PRODUCT_IDS.getJobName()
        );
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/checkouts/materialize")
    public ResponseEntity materialize() throws JobInstanceAlreadyCompleteException, InvalidJobParametersException, JobExecutionAlreadyRunningException, JobRestartException {
        this.asyncJobManager.runJob(JobNames.MATERIALIZE_CHECKOUTS.getJobName());
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/products/recommendations/recompute")
    public ResponseEntity recompute() throws IOException {
        this.productCommandHandler.buildAsyncRecommendations();
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/products/recommendations/hydrate")
    public ResponseEntity hydrate() throws JobInstanceAlreadyCompleteException, InvalidJobParametersException, JobExecutionAlreadyRunningException, JobRestartException {
        this.asyncJobManager.runJob(JobNames.HYDRATE_RECOMMENDATIONS.getJobName());
        return ResponseEntity.accepted().build();
    }

    @PostMapping("products/recommendations/refresh")
    public ResponseEntity refresh() throws JobInstanceAlreadyCompleteException, InvalidJobParametersException, JobExecutionAlreadyRunningException, JobRestartException {
        this.asyncJobManager.runJob(JobNames.REFRESH_COLLABORATIVE_SCORES.getJobName());
        return ResponseEntity.accepted().build();
    }

    @PostMapping("products/vectorize")
    public ResponseEntity vectorize() throws JobInstanceAlreadyCompleteException, InvalidJobParametersException, JobExecutionAlreadyRunningException, JobRestartException {
        this.asyncJobManager.runJob(JobNames.VECTORIZE_PRODUCTS.getJobName());
        return ResponseEntity.accepted().build();
    }
}
