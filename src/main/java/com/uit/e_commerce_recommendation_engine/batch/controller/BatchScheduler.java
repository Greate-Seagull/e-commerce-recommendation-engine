package com.uit.e_commerce_recommendation_engine.batch.controller;

import com.uit.e_commerce_recommendation_engine.batch.domain.JobNames;
import com.uit.e_commerce_recommendation_engine.batch.infrastructure.AsyncJobManager;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.persistence.job.SaleMaintainer;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.persistence.job.SellingMaintainer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@EnableScheduling
@Slf4j
public class BatchScheduler {
    private final AsyncJobManager asyncJobManager;
    private final SaleMaintainer saleMaintainer;
    private final SellingMaintainer sellingMaintainer;

    public BatchScheduler(AsyncJobManager asyncJobManager, SaleMaintainer saleMaintainer, SellingMaintainer sellingMaintainer) {
        this.asyncJobManager = asyncJobManager;
        this.saleMaintainer = saleMaintainer;
        this.sellingMaintainer = sellingMaintainer;
    }

    private void tryRun(CheckedRunnable runnable) {
        try {
            runnable.run();
        } catch (Exception e) {
            log.error(e.getMessage());
        }
    }

    @Scheduled(cron = "0 0 0 * * *")
    @Async
    public void refreshSellingScores() {
        this.sellingMaintainer.refresh();
    }

    @Scheduled(cron = "0 0,30 * * * *")
    @Async
    public void refreshSaleScores() {
        this.saleMaintainer.refresh();
    }

    @Scheduled(cron = "0 0 */6 * * *")
    public void refreshCollaborativeScores() {
        this.tryRun(() -> this.asyncJobManager.runJobs(JobNames.REFRESH_COLLABORATIVE_SCORES.getJobName()));
    }

    @FunctionalInterface
    public interface CheckedRunnable {
        void run() throws Exception;
    }
}
