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
public class SpringBatchHydrateRecommendationsConfig {
    @Bean(name = "hydrateRecommendationsJob")
    public Job syncSurrogateAccountIdJob(
            @Qualifier("hydrateRecommendationsStep") Step hydrateRecommendationsStep,
            JobRepository jobRepo
    ) {
        return new JobBuilder(JobNames.HYDRATE_RECOMMENDATIONS.getJobName(), jobRepo)
                .start(hydrateRecommendationsStep)
                .build();
    }

    @Bean(name = "hydrateRecommendationsStep")
    public Step hydrateRecommendationsStep(
            JobRepository jobRepo,
            @Qualifier("hydrateRecommendationsTasklet") Tasklet hydrateRecommendationsTasklet) {
        return new StepBuilder(JobNames.HYDRATE_RECOMMENDATIONS.getStepName(), jobRepo)
                .tasklet(hydrateRecommendationsTasklet)
                .build();
    }

    @Bean(name = "hydrateRecommendationsTasklet")
    public Tasklet hydrateRecommendationsTasklet(JdbcTemplate jdbcTemplate) {
        return new Tasklet() {

            @Override
            public @Nullable RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
                String sql = """
                        INSERT INTO recommendations (account_id, product_id, score)
                        SELECT surrogate_account_ids.account_id,
                               surrogate_product_ids.product_id,
                               temp_recommendations.score
                        FROM temp_recommendations
                        JOIN surrogate_account_ids ON surrogate_account_ids.id = temp_recommendations.surrogate_account_id
                        JOIN surrogate_product_ids ON surrogate_product_ids.id = temp_recommendations.surrogate_product_id
                        ON CONFLICT (account_id, product_id)
                        DO UPDATE SET score = EXCLUDED.score
                        """;
                jdbcTemplate.update(sql);
                return RepeatStatus.FINISHED;
            }
        };
    }
}
