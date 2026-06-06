package com.uit.web_server.product.infrastructure.client.spark;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.uit.common_models.RecommendationArgs;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;

@Component
@Slf4j
public class SparkClient {
    private final String sparkHost;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(
            1, r -> {
                Thread t = new Thread(r, "spark-job-poller");
                t.setDaemon(true);
                return t;
            }
    );

    public SparkClient(
            @Value("${app.recommendation.spark-host}") String sparkHost,
            RestClient restClient, ObjectMapper objectMapper
    ) {
        this.sparkHost = sparkHost;
        this.restClient = restClient;
        this.objectMapper = objectMapper;
    }

    public SparkSubmitResponse submit(@NonNull RecommendationArgs args, JarJob job) throws IOException {
        Map<String, Object> body = Map.of(
                "action", "CreateSubmissionRequest",
                "clientSparkVersion", "4.1.2",
                "appResource", job.path(),
                "mainClass", job.main(),
                "appArgs", args.getCliArgs(),
                "sparkProperties", Map.of(
                        "spark.master", this.getMasterUrl(),
                        "spark.app.name", job.name() == null ? job.main() : job.name(),
                        "spark.jars", job.path()
                ),
                "environmentVariables", args.getEnvArgs()
        );

        byte[] raw = restClient.post()
                .uri(this.getServiceUrl() + "/v1/submissions/create")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .toEntity(byte[].class)
                .getBody();

        return objectMapper.readValue(raw, SparkSubmitResponse.class);
    }

    private String getServiceUrl() {
        return "http://" + this.sparkHost + ":6066";
    }

    private @NonNull String getMasterUrl() {
        return "spark://" + this.sparkHost + ":7077";
    }

    public CompletableFuture<Void> waitFor(String submissionId) {
        log.info("[waitFor] started with submissionId: {}", submissionId);
        CompletableFuture<Void> future = new CompletableFuture<>();
        AtomicReference<ScheduledFuture<?>> scheduledRef = new AtomicReference<>();
        Runnable polling = () -> {
            try {
                var response = restClient.get()
                        .uri(this.getServiceUrl() + "/v1/submissions/status/" + submissionId)
                        .retrieve()
                        .toEntity(byte[].class)
                        .getBody();

                var status = this.objectMapper.readValue(response, SparkStatusResponse.class);

                if (status == null)
                    return;

                switch (status.driverState()) {
                    case "FINISHED" -> {
                        log.info("[waitFor] completed with submissionId: {}", submissionId);
                        future.complete(null);
                        cancelTask(scheduledRef);
                    }
                    case "ERROR", "FAILED", "KILLED" -> {
                        log.warn("[waitFor] failed with submissionId: {}, state: {}, message: {}",
                                submissionId, status.driverState(), status.message());
                        future.completeExceptionally(
                                new RuntimeException(String.format("Spark job %s failed: %s", submissionId, status.message()))
                        );
                        cancelTask(scheduledRef);
                    }
                }
            } catch (IOException e) {
                log.warn("[waitFor] polling error with submissionId: {}",
                        submissionId, e);
                future.completeExceptionally(
                        new RuntimeException(e)
                );
                cancelTask(scheduledRef);
            }
        };
        ScheduledFuture<?> scheduled = scheduler.scheduleAtFixedRate(polling, 0, 5, TimeUnit.SECONDS);
        scheduledRef.set(scheduled);
        future.whenComplete((result, error) -> cancelTask(scheduledRef));
        return future;
    }

    private void cancelTask(AtomicReference<ScheduledFuture<?>> scheduledRef) {
        ScheduledFuture<?> task = scheduledRef.getAndSet(null);
        if (task != null) {
            task.cancel(false);
        }
    }
}
