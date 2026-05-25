package com.uit.e_commerce_recommendation_engine.batch.infrastructure.config.collaborative_filtering_pipeline;

import com.uit.e_commerce_recommendation_engine.batch.domain.JobNames;
import org.jspecify.annotations.Nullable;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class SpringBatchSyncSurrogateProductIdsConfig {
    @Bean(name = "syncSurrogateProductIdsJob")
    public Job syncSurrogateProductIdsJob(
            @Qualifier("syncSurrogateProductIdsStep") Step syncSurrogateProductIdsStep,
            JobRepository jobRepo
    ) {
        return new JobBuilder(JobNames.SYNC_SURROGATE_PRODUCT_IDS.getJobName(), jobRepo)
                .start(syncSurrogateProductIdsStep)
                .build();
    }

    @Bean(name = "syncSurrogateProductIdsStep")
    public Step syncSurrogateProductIdsStep(
            JobRepository jobRepo,
            @Qualifier("syncSurrogateProductIdsTasklet") Tasklet syncSurrogateProductIdsTasklet) {
        return new StepBuilder(JobNames.SYNC_SURROGATE_PRODUCT_IDS.getStepName(), jobRepo)
                .tasklet(syncSurrogateProductIdsTasklet)
                .build();
    }

    @Bean(name = "syncSurrogateProductIdsTasklet")
    public Tasklet syncSurrogateProductIdsTasklet(JdbcTemplate jdbcTemplate) {
        return new Tasklet() {

            @Override
            public @Nullable RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
                String sql = """
                        INSERT INTO surrogate_product_ids (product_id)
                        SELECT p.id
                        FROM products p
                        ON CONFLICT (product_id) DO NOTHING
                        """;
                jdbcTemplate.update(sql);
                return RepeatStatus.FINISHED;
            }
        };
    }
}
