package com.uit.web_server.product.infrastructure.client.spark;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SparkStatusResponse(
        String submissionId,
        String driverState,
        String message
) {
}
