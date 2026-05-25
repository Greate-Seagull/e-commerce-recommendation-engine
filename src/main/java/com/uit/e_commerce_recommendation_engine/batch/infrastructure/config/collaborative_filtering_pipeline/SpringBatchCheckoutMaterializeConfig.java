package com.uit.e_commerce_recommendation_engine.batch.infrastructure.config.collaborative_filtering_pipeline;

import com.uit.e_commerce_recommendation_engine.batch.domain.JobNames;
import com.uit.e_commerce_recommendation_engine.checkout.infrastructure.persistence.JpaCheckoutRepository;
import com.uit.e_commerce_recommendation_engine.checkout.infrastructure.projection.JpaBoughtItemProjection;
import org.jspecify.annotations.Nullable;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.partition.Partitioner;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class SpringBatchCheckoutMaterializeConfig {
    @Bean(name = "checkoutMaterializeJob")
    Job checkoutMaterializeJob(
            JobRepository jobRepo,
            @Qualifier("checkoutMaterializeSlaveStep") Step checkoutMaterializeStep
    ) {
        return new JobBuilder(JobNames.MATERIALIZE_CHECKOUTS.getJobName(), jobRepo)
                .start(checkoutMaterializeStep)
                .build();
    }

    //    @Bean(name = "checkoutMaterializeMasterStep")
    Step checkoutMaterializeMasterStep(
            JobRepository jobRepo,
            TaskExecutor taskExecutor,
            @Qualifier("checkoutMaterializeSlaveStep") Step checkoutMaterializeSlaveStep,
            @Qualifier("checkoutMaterializePartitioner") Partitioner checkoutMaterializePartitioner
    ) {
        return new StepBuilder("checkout-materialize-master-step", jobRepo)
                .partitioner("checkout-materialize-slave-step", checkoutMaterializePartitioner)
                .step(checkoutMaterializeSlaveStep)
                .taskExecutor(taskExecutor)
                .gridSize(10)
                .build();
    }

    @Bean(name = "checkoutMaterializeSlaveStep")
    public Step checkoutMaterializeSlaveStep(
            JobRepository jobRepo,
            @Qualifier("checkoutMaterializeTasklet") Tasklet checkoutMaterializeTasklet
    ) {
        return new StepBuilder(JobNames.MATERIALIZE_CHECKOUTS.getStepName(), jobRepo)
                .tasklet(checkoutMaterializeTasklet)
                .build();
    }

    //    @Bean(name = "checkoutMaterializePartitioner")
    public Partitioner checkoutMaterializePartitioner(JpaBoughtItemProjection projection) {
        return gridSize -> {
            Long minId = projection.findMinId();
            Long maxId = projection.findMaxId();
            Map<String, ExecutionContext> partitions = new HashMap<>();
            if (minId == null || maxId == null || minId >= maxId) {
                ExecutionContext context = new ExecutionContext();
                context.putLong("startId", 0);
                context.putLong("endId", 0);
                partitions.put("partition0", context);
                return partitions;
            }

            long idRange = maxId - minId + 1;
            long partitionSize = Math.ceilDiv(idRange, gridSize);

            for (long i = 0; i < gridSize; i++) {
                long startId = minId + i * partitionSize;
                if (startId > maxId)
                    break;

                long endId = Math.min(startId + partitionSize - 1, maxId);

                ExecutionContext currentContext = new ExecutionContext();
                currentContext.putLong("startId", startId);
                currentContext.putLong("endId", endId);
                partitions.put("partition" + i, currentContext);
            }

            return partitions;
        };
    }

    @Bean(name = "checkoutMaterializeTasklet")
    public Tasklet checkoutMaterializeTasklet(JpaCheckoutRepository repo) {
        return new Tasklet() {
            @Override
            public @Nullable RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
//                ExecutionContext ctx = chunkContext.getStepContext()
//                        .getStepExecution()
//                        .getExecutionContext();
//
//                Long startId = ctx.getLong("startId");
//                Long endId = ctx.getLong("endId");
//                repo.materialize(startId, endId);
                repo.materialize();

//                log.info("Partition {} completed: id {} ~ {} | Rows affected: {}",
//                        ctx.getInt("partitionNumber"), startId, endId, rowsAffected);

                return RepeatStatus.FINISHED;
            }
        };
    }
}
