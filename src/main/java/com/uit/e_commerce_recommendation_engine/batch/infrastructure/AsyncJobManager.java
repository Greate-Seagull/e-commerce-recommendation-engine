package com.uit.e_commerce_recommendation_engine.batch.infrastructure;

import com.uit.e_commerce_recommendation_engine.utils.custom.Result;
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
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
public class AsyncJobManager {
    private final JobOperator jobOperator;
    private final JobRegistry jobRegistry;

    public AsyncJobManager(
            @Qualifier("myAsyncJobOperator") JobOperator jobOperator,
            JobRegistry jobRegistry
    ) {
        this.jobOperator = jobOperator;
        this.jobRegistry = jobRegistry;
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

    private JobParametersBuilder buildParameters() {
        return new JobParametersBuilder()
                .addLong("timestamp", System.currentTimeMillis());
    }

    public void runJob(String name) throws JobInstanceAlreadyCompleteException, InvalidJobParametersException, JobExecutionAlreadyRunningException, JobRestartException {
        final var job = this.getJob(name);

        JobParameters params = this.buildParameters().toJobParameters();

        this.jobOperator.start(job, params);
    }

    public void runJobs(String... names) throws JobInstanceAlreadyCompleteException, InvalidJobParametersException, JobExecutionAlreadyRunningException, JobRestartException {
        var result = this.getJobs(names);
        if (!result.getFailures().isEmpty())
            throw new RuntimeException(result.composeErrorMessage());

        JobParameters params = this.buildParameters().toJobParameters();

        for (Job job : result.getSuccesses()) {
            this.jobOperator.start(job, params);
        }
    }

    public void runFileProcessingJob(String name, String path) throws JobInstanceAlreadyCompleteException, InvalidJobParametersException, JobExecutionAlreadyRunningException, JobRestartException {
        final var job = this.getJob(name);

        JobParameters params = this.buildParameters()
                .addString("filePath", path)
                .toJobParameters();

        this.jobOperator.start(job, params);
    }
}
