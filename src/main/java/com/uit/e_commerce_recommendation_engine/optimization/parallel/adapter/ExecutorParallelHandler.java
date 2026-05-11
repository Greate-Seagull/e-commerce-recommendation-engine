package com.uit.e_commerce_recommendation_engine.optimization.parallel.adapter;

import com.uit.e_commerce_recommendation_engine.optimization.parallel.port.ParallelHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.function.Function;

//@Component
public class ExecutorParallelHandler implements ParallelHandler {
    private final Executor executor;

    public ExecutorParallelHandler(Executor executor) {
        this.executor = executor;
    }

    @Override
    public <I, O> List<O> parallel(List<I> upload, int batchSize, Function<List<I>, O> callback) {
        List<CompletableFuture<O>> futures = new ArrayList<>();
        for (int i = 0; i < upload.size(); i += batchSize) {
            List<I> sub = upload.subList(i, Math.min(i + batchSize, upload.size()));
            var future = CompletableFuture.supplyAsync(
                    () -> callback.apply(sub),
                    this.executor
            );
            futures.add(future);
        }

        return futures.stream()
                .map(CompletableFuture::join)
                .toList();
    }

    @Override
    public <I> void parallel(List<I> data, int batchSize, Consumer<List<I>> callback) {
        List<CompletableFuture<Void>> futures = new ArrayList<>();
        for (int i = 0; i < data.size(); i += batchSize) {
            List<I> sub = data.subList(i, Math.min(i + batchSize, data.size()));
            var future = CompletableFuture.runAsync(
                    () -> callback.accept(sub),
                    this.executor
            );
            futures.add(future);
        }

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
    }

    @Override
    public <I> void parallel(List<I> data, Consumer<List<I>> callback) {
        int threads = Runtime.getRuntime().availableProcessors();
        this.parallel(data, data.size() / threads, callback);
    }

    @Override
    public <I> void parallelByCount(List<I> data, int batchCount, Consumer<List<I>> callback) {
        this.parallel(data, data.size() / batchCount, callback);
    }
}
