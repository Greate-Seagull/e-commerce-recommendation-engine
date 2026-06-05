package com.uit.web_server.utils.custom;

import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;

public record Config(
        AppConfig appConfig,
        DataSourceProperties datasource
) {
}
