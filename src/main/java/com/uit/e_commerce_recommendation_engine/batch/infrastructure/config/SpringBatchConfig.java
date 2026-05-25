package com.uit.e_commerce_recommendation_engine.batch.infrastructure.config;

import org.springframework.batch.core.configuration.JobRegistry;
import org.springframework.batch.core.configuration.support.MapJobRegistry;
import org.springframework.batch.core.launch.support.JobOperatorFactoryBean;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.SimpleAsyncTaskExecutor;

@Configuration
public class SpringBatchConfig {
    //    @Bean(name = "myAsyncJobOperator")
//    public JobOperator myAsyncJobOperator(JobRepository jobRepository
//    ) throws Exception {
//        TaskExecutorJobOperator operator = new TaskExecutorJobOperator();
//        operator.setJobRepository(jobRepository);
//        operator.setJobRegistry(new MapJobRegistry());
//        operator.setTaskExecutor(new SimpleAsyncTaskExecutor("job-operator-"));
//        operator.afterPropertiesSet();
//        return operator;
//    }
    @Bean(name = "myAsyncJobOperator")
    public JobOperatorFactoryBean myAsyncJobOperator(
            JobRepository jobRepository,
            JobRegistry jobRegistry
    ) {
        var factory = new JobOperatorFactoryBean();
        factory.setJobRepository(jobRepository);
        factory.setJobRegistry(jobRegistry);
        factory.setTaskExecutor(new SimpleAsyncTaskExecutor("job-operator-"));
        // Spring tự gọi những method này đúng thứ tự không cần thủ công
//        factory.afterPropertiesSet();
//        return factory.getObject();
        return factory;
    }

    @Bean
    public JobRegistry jobRegistry() {
        return new MapJobRegistry();
    }
}
