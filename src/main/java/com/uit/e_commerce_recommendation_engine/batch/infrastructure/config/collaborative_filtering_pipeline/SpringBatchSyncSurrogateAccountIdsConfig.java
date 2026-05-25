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
public class SpringBatchSyncSurrogateAccountIdsConfig {
    @Bean(name = "syncSurrogateAccountIdsJob")
    public Job syncSurrogateAccountIdsJob(
            @Qualifier("syncSurrogateAccountIdsStep") Step syncSurrogateAccountIdsStep,
            JobRepository jobRepo
    ) {
        return new JobBuilder(JobNames.SYNC_SURROGATE_ACCOUNT_IDS.getJobName(), jobRepo)
                .start(syncSurrogateAccountIdsStep)
                .build();
    }

    @Bean(name = "syncSurrogateAccountIdsStep")
    public Step syncSurrogateAccountIdsStep(
            JobRepository jobRepo,
            @Qualifier("syncSurrogateAccountIdsTasklet") Tasklet syncSurrogateAccountIdsTasklet) {
        return new StepBuilder(JobNames.SYNC_SURROGATE_ACCOUNT_IDS.getStepName(), jobRepo)
                .tasklet(syncSurrogateAccountIdsTasklet)
                .build();
    }

    @Bean(name = "syncSurrogateAccountIdsTasklet")
    public Tasklet syncSurrogateAccountIdsTasklet(JdbcTemplate jdbcTemplate) {
        return new Tasklet() {

            @Override
            public @Nullable RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
                String sql = """
                        INSERT INTO surrogate_account_ids (account_id)
                        SELECT a.id
                        FROM accounts a
                        ON CONFLICT (account_id) DO NOTHING
                        """;
                jdbcTemplate.update(sql);
                return RepeatStatus.FINISHED;
            }
        };
    }
}
