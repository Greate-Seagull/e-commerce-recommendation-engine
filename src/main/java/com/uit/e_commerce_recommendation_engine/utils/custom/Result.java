package com.uit.e_commerce_recommendation_engine.utils.custom;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Result<T> {
    private final List<T> successes = new ArrayList<>();
    private final List<String> failures = new ArrayList<>();

    public void succeed(T t) {
        this.successes.add(t);
    }

    public void fail(String t) {
        this.failures.add(t);
    }

    public List<T> getSuccesses() {
        return successes;
    }

    public List<String> getFailures() {
        return failures;
    }

    public String composeErrorMessage() {
        return this.failures.stream()
                .map(fail -> "- " + fail)
                .collect(Collectors.joining("\n"));
    }
}
