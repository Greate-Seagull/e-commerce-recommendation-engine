package com.uit.common_models;

@FunctionalInterface
public interface ErrorCollector {
    void collect(String errorMessage);
}
