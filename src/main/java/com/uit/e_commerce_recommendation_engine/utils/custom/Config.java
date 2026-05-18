package com.uit.e_commerce_recommendation_engine.utils.custom;

import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;

public record Config(
        AppConfig appConfig,
        DataSourceProperties datasource
) {
}
