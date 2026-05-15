package com.uit.e_commerce_recommendation_engine.admin;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@RestController
@RequestMapping("/admin")
public class AdminController {
    private final JobOperator jobOperator;
    private final Job uploadJob;

    public AdminController(
            @Qualifier("myAsyncJobOperator") JobOperator jobOperator,
            @Qualifier("uploadJob") Job uploadJob
    ) {
        this.jobOperator = jobOperator;
        this.uploadJob = uploadJob;
    }

//    @PostMapping("/accounts/upload")
//    public ResponseEntity uploadAccounts(@RequestParam("file") MultipartFile file) throws IOException {
//        this.accountCommandHandler.uploadFromCsv(file.getInputStream());
//        return ResponseEntity.noContent().build();
//    }

    @PostMapping("/accounts/upload")
    public ResponseEntity uploadAccounts(@RequestParam("file") MultipartFile file) throws IOException, JobInstanceAlreadyCompleteException, InvalidJobParametersException, JobExecutionAlreadyRunningException, JobRestartException {
        Path tempFile = Files.createTempFile("account-upload-", ".csv");
        file.transferTo(tempFile);

        JobParameters params = new JobParametersBuilder()
                .addString("filePath", tempFile.toString())
                .addLong("timestamp", System.currentTimeMillis())
                .toJobParameters();

        this.jobOperator.start(uploadJob, params);

        return ResponseEntity.accepted().build();
    }
}
