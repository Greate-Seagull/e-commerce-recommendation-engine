package com.uit.e_commerce_recommendation_engine.product.infrastructure.vector;

import com.uit.e_commerce_recommendation_engine.batch.domain.JobNames;
import com.uit.e_commerce_recommendation_engine.product.domain.VectorizedProductMaterial;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.AsyncTaskExecutor;

import javax.sql.DataSource;
import java.util.ArrayList;

@Configuration
public class SpringBatchVectorizeProductsConfig {
    @Bean(name = "vectorizeProductsJob")
    public Job vectorizeProductsJob(
            JobRepository jobRepo,
            @Qualifier("vectorizeProductsStep") Step vectorizeProductsStep) {
        return new JobBuilder(JobNames.VECTORIZE_PRODUCTS.getJobName(), jobRepo)
                .start(vectorizeProductsStep)
                .build();
    }

    @Bean(name = "vectorizeProductsStep")
    public Step vectorizeProductsStep(
            JobRepository jobRepo,
            @Qualifier("vectorizeProductsReader") ItemReader<VectorizedProductMaterial> reader,
            @Qualifier("vectorizeProductsWriter") ItemWriter<VectorizedProductMaterial> writer,
            @Qualifier("stepWorkerExecutor") AsyncTaskExecutor taskExecutor
    ) {
        return new StepBuilder(JobNames.VECTORIZE_PRODUCTS.getStepName(), jobRepo)
                .<VectorizedProductMaterial, VectorizedProductMaterial>chunk(500)
                .reader(reader)
                .writer(writer)
                .taskExecutor(taskExecutor)
                .faultTolerant()
                .retry(Exception.class)
                .retryLimit(3)
                .build();
    }

    @Bean(name = "vectorizeProductsReader")
    public ItemReader<VectorizedProductMaterial> vectorizeProductsReader(DataSource datasource) {
        return new JdbcCursorItemReaderBuilder<VectorizedProductMaterial>()
                .name("vectorize-products-reader")
                .dataSource(datasource)
                .sql("""
                        SELECT id, name
                        FROM products
                        ORDER BY id
                        """)
                .rowMapper((rs, rowNum) ->
                        new VectorizedProductMaterial(
                                rs.getString("id"),
                                rs.getString("name")
                        )
                )
                .fetchSize(500)
                .saveState(true)
                .build();
    }

    @Bean(name = "vectorizeProductsWriter")
    public ItemWriter<VectorizedProductMaterial> vectorizeProductsWriter(SpringAIProductVectorRepository vectorRepo) {
        return (chunk)
                -> vectorRepo.ingestAll(new ArrayList<>(chunk.getItems()));
    }
}
