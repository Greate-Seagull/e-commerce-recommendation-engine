package com.uit.web_server.batch.controller;

import com.uit.web_server.batch.domain.JobNames;
import com.uit.web_server.batch.infrastructure.AsyncJobManager;
import com.uit.web_server.product.infrastructure.persistence.job.CollaborativeRecMaintainer;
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

    private final CollaborativeRecMaintainer collabMaintainer;

    public AdminBatchController(
            AsyncJobManager asyncJobManager,
            CollaborativeRecMaintainer collabMaintainer
    ) {
        this.asyncJobManager = asyncJobManager;
        this.collabMaintainer = collabMaintainer;
    }

    @PostMapping("/accounts/upload")
    public ResponseEntity uploadAccounts(@RequestParam("file") MultipartFile file) throws IOException, JobInstanceAlreadyCompleteException, InvalidJobParametersException, JobExecutionAlreadyRunningException, JobRestartException {
        Path tempFile = Files.createTempFile("account-upload-", ".csv");
        file.transferTo(tempFile);

        this.asyncJobManager.runFileProcessingJob(JobNames.UPLOAD_ACCOUNTS.getJobName(), tempFile.toString());

        return ResponseEntity.accepted().build();
    }

    @PostMapping("/surrogate-ids/sync")
    public ResponseEntity syncSurrogateIds() {
        this.collabMaintainer.syncSurrogateAccountIds();
        this.collabMaintainer.syncSurrogateProductIds();
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/checkouts/materialize")
    public ResponseEntity materialize() {
        this.collabMaintainer.denormalizeBoughtItems();
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/products/recommendations/recompute")
    public ResponseEntity recompute() {
        this.collabMaintainer.buildRecommendations();
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/products/recommendations/hydrate")
    public ResponseEntity hydrate() {
        this.collabMaintainer.hydrateRecommendations();
        return ResponseEntity.accepted().build();
    }

    @PostMapping("products/recommendations/refresh")
    public ResponseEntity refresh() {
        this.collabMaintainer.refresh();
        return ResponseEntity.accepted().build();
    }

    @PostMapping("products/vectorize")
    public ResponseEntity vectorize() throws JobInstanceAlreadyCompleteException, InvalidJobParametersException, JobExecutionAlreadyRunningException, JobRestartException {
        this.asyncJobManager.runJob(JobNames.VECTORIZE_PRODUCTS.getJobName());
        return ResponseEntity.accepted().build();
    }
}
