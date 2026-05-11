package com.uit.e_commerce_recommendation_engine.admin;

import com.uit.e_commerce_recommendation_engine.account.application.command.AccountCommandHandler;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.InvalidJobParametersException;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.*;
import org.springframework.batch.core.launch.support.TaskExecutorJobOperator;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.core.task.TaskExecutor;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@RestController
@RequestMapping("/admin")
public class AdminController {
    private final AccountCommandHandler accountCommandHandler;

    private final JobOperator jobOperator;
    private final Job job;

    public AdminController(AccountCommandHandler accountCommandHandler,
                           @Qualifier("myAsyncJobOperator") JobOperator jobOperator,
                           Job job) {
        this.accountCommandHandler = accountCommandHandler;
        this.jobOperator = jobOperator;
        this.job = job;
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

        this.jobOperator.start(job, params);

        return ResponseEntity.accepted().build();
    }
}
