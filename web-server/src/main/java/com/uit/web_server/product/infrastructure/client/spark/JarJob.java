package com.uit.web_server.product.infrastructure.client.spark;

import org.jspecify.annotations.NonNull;

public record JarJob(
        @NonNull String path,
        @NonNull String main,
        String name
) {
}
