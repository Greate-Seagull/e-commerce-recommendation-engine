package com.uit.e_commerce_recommendation_engine.optimization.parallel.port;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

public interface ParallelHandler {
    <I, O> List<O> parallel(List<I> upload, int batchSize, Function<List<I>, O> callback);
    <I> void parallel(List<I> data, int batchSize, Consumer<List<I>> callback);
    <I> void parallel(List<I> data, Consumer<List<I>> callback);
    <I> void parallelByCount(List<I> data, int count, Consumer<List<I>> callback);
}
