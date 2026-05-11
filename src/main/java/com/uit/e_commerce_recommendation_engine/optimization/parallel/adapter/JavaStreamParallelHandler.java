package com.uit.e_commerce_recommendation_engine.optimization.parallel.adapter;

import com.uit.e_commerce_recommendation_engine.optimization.parallel.port.ParallelHandler;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

@Component
public class JavaStreamParallelHandler implements ParallelHandler {
    @Override
    public <I, O> List<O> parallel(List<I> data, int batchSize, Function<List<I>, O> callback) {
        List<List<I>> batches = partition(data, batchSize);
        return batches.parallelStream()
                .map(callback)
                .toList();
    }

    private <I> @NonNull List<List<I>> partition(List<I> data, int batchSize) {
        List<List<I>> batches = new ArrayList<>();
        for (int i = 0; i < data.size(); i += batchSize) {
            batches.add(data.subList(i, Math.min(i + batchSize, data.size())));
        }
        return batches;
    }

    @Override
    public <I> void parallel(List<I> data, int batchSize, Consumer<List<I>> callback) {
        List<List<I>> batches = partition(data, batchSize);
        batches.parallelStream()
                .forEach(callback);
    }

    @Override
    public <I> void parallel(List<I> data, Consumer<List<I>> callback) {
        int threads = Runtime.getRuntime().availableProcessors();
        this.parallel(data, data.size() / threads, callback);
    }

    @Override
    public <I> void parallelByCount(List<I> data, int count, Consumer<List<I>> callback) {
        this.parallel(data, data.size() / count, callback);
    }
}
