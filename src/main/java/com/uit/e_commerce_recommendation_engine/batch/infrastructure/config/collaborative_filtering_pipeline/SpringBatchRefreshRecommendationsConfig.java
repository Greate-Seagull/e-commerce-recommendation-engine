package com.uit.e_commerce_recommendation_engine.batch.infrastructure.config.collaborative_filtering_pipeline;

import com.uit.e_commerce_recommendation_engine.batch.domain.JobNames;
import com.uit.e_commerce_recommendation_engine.product.application.command.ProductCommandHandler;
import org.jspecify.annotations.Nullable;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.FlowBuilder;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.flow.Flow;
import org.springframework.batch.core.job.flow.support.SimpleFlow;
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
import org.springframework.core.task.SimpleAsyncTaskExecutor;

@Configuration
public class SpringBatchRefreshRecommendationsConfig {
    @Bean(name = "refreshRecommendationsJob")
    public Job refreshRecommendationsJob(
            JobRepository jobRepo,
            @Qualifier("syncSurrogateAccountIdsStep") Step syncSurrogateAccountIdsStep,
            @Qualifier("syncSurrogateProductIdsStep") Step syncSurrogateProductIdsStep,
            @Qualifier("checkoutMaterializeSlaveStep") Step materializeCheckoutsStep,
            @Qualifier("buildRecommendationsStep") Step buildRecommendationsStep,
            @Qualifier("hydrateRecommendationsStep") Step hydrateRecommendationsStep
    ) {
        Flow syncSurrogateIdsFlow = new FlowBuilder<SimpleFlow>("sync-surrogate-ids-flow")
                .split(new SimpleAsyncTaskExecutor("sync-surrogate-ids-executor"))
                .add(
                        new FlowBuilder<SimpleFlow>("sync-1").from(syncSurrogateAccountIdsStep).build(),
                        new FlowBuilder<SimpleFlow>("sync-2").from(syncSurrogateProductIdsStep).build()
                )
                .build();

        return new JobBuilder(JobNames.REFRESH_COLLABORATIVE_SCORES.getJobName(), jobRepo)
                .start(syncSurrogateIdsFlow)
                .next(materializeCheckoutsStep)
                .next(buildRecommendationsStep)
                .next(hydrateRecommendationsStep)
                .build().build();
    }

    @Bean(name = "buildRecommendationsStep")
    public Step buildRecommendationsStep(
            JobRepository jobRepo,
            @Qualifier("buildRecommendationsTasklet") Tasklet buildRecommendationsTasklet) {
        return new StepBuilder("build-recommendations-step", jobRepo)
                .tasklet(buildRecommendationsTasklet)
                .build();
    }

    @Bean(name = "buildRecommendationsTasklet")
    public Tasklet buildRecommendationsTasklet(ProductCommandHandler commandHandler) {
        return new Tasklet() {

            @Override
            public @Nullable RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
                commandHandler.buildRecommendations();
                return RepeatStatus.FINISHED;
            }
        };
    }
}
