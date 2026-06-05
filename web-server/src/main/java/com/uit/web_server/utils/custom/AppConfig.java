package com.uit.web_server.utils.custom;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppConfig(
        Table table,
        Recommendation recommendation
) {
    public record Recommendation(
            String jarPath,
            String containerName,
            String binaryPath,
            String containerDbUrl
    ) {
    }

    public record Table(
            String interaction,
            String tempRecommendation
    ) {
    }
}
