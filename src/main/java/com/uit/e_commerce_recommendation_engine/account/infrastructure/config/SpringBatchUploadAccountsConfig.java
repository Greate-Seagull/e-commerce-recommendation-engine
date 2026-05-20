package com.uit.e_commerce_recommendation_engine.account.infrastructure.config;

import com.uit.e_commerce_recommendation_engine.account.application.command.AccountCommandHandler;
import com.uit.e_commerce_recommendation_engine.account.application.port.AccountRepository;
import com.uit.e_commerce_recommendation_engine.account.domain.Account;
import com.uit.e_commerce_recommendation_engine.account.infrastructure.persistence.JpaAccountRepository;
import com.uit.e_commerce_recommendation_engine.account.presentation.view.AccountUpload;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.listener.JobExecutionListener;
import org.springframework.batch.core.listener.StepExecutionListener;
import org.springframework.batch.core.listener.StepListener;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.data.RepositoryItemWriter;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemWriterBuilder;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.dao.DataIntegrityViolationException;

import javax.sql.DataSource;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Configuration
public class SpringBatchUploadAccountsConfig {
    @Bean(name = "uploadJob")
    Job uploadJob(
            JobRepository jobRepository,
            @Qualifier("uploadStep") Step uploadStep
    ) {
        return new JobBuilder("upload-job", jobRepository)
                .start(uploadStep)
                .listener(cleanUpListener())
                .build();
    }

    @Bean(name = "uploadStep")
    Step uploadStep(JobRepository jobRepository,
                    ItemReader<AccountUpload> reader,
                    ItemWriter<Account> writer,
                    ItemProcessor<AccountUpload, Account> processor,
                    @Qualifier("stepWorkerExecutor") AsyncTaskExecutor executor
    ) {
        return new StepBuilder("upload-step", jobRepository)
                .<AccountUpload, Account>chunk(500)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .listener(readerListener(reader))
                .taskExecutor(executor)
                .faultTolerant()
                .skip(IllegalArgumentException.class)
                .skip(DataIntegrityViolationException.class)
                .skipLimit(Integer.MAX_VALUE)
                .build();
    }

    @Bean
//    @StepScope
    ItemReader<AccountUpload> uploadReader() {
        return new FlatFileItemReaderBuilder<AccountUpload>()
                .name("account-reader")
                .delimited()
                .names("username", "password", "roles")
                .targetType(AccountUpload.class)
                .linesToSkip(1) // Skip header
                .build();
    }

    @Bean
    public ItemWriter<Account> accountJdbcWriter(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<Account>()
                .dataSource(dataSource)
                .sql("""
                        INSERT INTO accounts ON (username, password, roles)
                        VALUES (:username, :password, :roles)
                        ON CONFLICT DO NOTHING
                        """)
                .beanMapped()
                .build();
    }

//    @Bean
    ItemWriter<Account> accountWriter(AccountRepository repo) {
        return chunk -> {
            List<Account> accounts = new ArrayList<>(chunk.getItems());
            repo.saveAll(accounts);
        };
    }

    //    @Bean
    ItemWriter<Account> accountWriter() {
        final String PATH = "D:/data/processed-data/spring-batch-account-test.csv";
        return new FlatFileItemWriterBuilder<Account>()
                .name("account-writer")
                .resource(new FileSystemResource(PATH))
                .delimited()
                .delimiter(",")
                .names("id", "username", "password", "roles")
                .headerCallback(writer -> writer.write("id,username,password,roles"))
                .build();
    }

    @Bean
    ItemProcessor<AccountUpload, Account> accountProcessor(AccountCommandHandler commandHandler) {
        return commandHandler::create;
    }

    @Bean
    StepListener readerListener(ItemReader<AccountUpload> reader) {
        return new StepExecutionListener() {
            @Override
            public void beforeStep(StepExecution stepExecution) {
                String filePath = stepExecution.getJobParameters().getString("filePath");
                if (filePath == null)
                    return;
                if (reader instanceof FlatFileItemReader<AccountUpload> fileReader)
                    fileReader.setResource(new FileSystemResource(filePath));
            }
        };
    }

    private JobExecutionListener cleanUpListener() {
        return new JobExecutionListener() {
            @Override
            public void afterJob(JobExecution jobExecution) {
                String filePath = jobExecution.getJobParameters().getString("filePath");
                if (filePath == null || filePath.isBlank())
                    return;
                try {
                    Files.deleteIfExists(Path.of(filePath));
                } catch (IOException ignore) {
                }
            }
        };
    }
}
