package com.uit.common_models;

import java.util.Optional;

public class EnvRecommendationArgs {
    String url;
    String username;
    String password;
    String driver;

    public String getUrl() {
        return url;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getDriver() {
        return driver;
    }

    public void collect(ErrorCollector errorCollector) {
        this.url = collectEnv("DB_URL", errorCollector);
        this.username = collectEnv("DB_USERNAME", errorCollector);
        this.password = collectEnv("DB_PASSWORD", errorCollector);
        this.driver = collectEnv("DB_DRIVER", errorCollector);
    }

    private String collectEnv(String name, ErrorCollector errorCollector) {
        String value = System.getenv(name);
        if (value == null)
            errorCollector.collect("Missing required environment variable: " + name);
        return value;
    }

    private String requireEnv(String name) {
        return Optional.ofNullable(System.getenv(name))
                .orElseThrow(() -> new IllegalArgumentException("Missing required environment variable: " + name));
    }
}
