package com.uit.e_commerce_recommendation_engine.config;

import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

public record Config(
        AppConfig appConfig,
        DataSourceProperties datasource
) {
}
