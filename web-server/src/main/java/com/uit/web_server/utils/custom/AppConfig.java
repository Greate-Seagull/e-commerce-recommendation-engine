package com.uit.web_server.utils.custom;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppConfig(
        Recommendation recommendation
) {
    public record Recommendation(
            String jarPath,
            String jarMain,
            String jarName,
            String loadTable,
            String saveTable,
            Integer topK
    ) {
    }
}
