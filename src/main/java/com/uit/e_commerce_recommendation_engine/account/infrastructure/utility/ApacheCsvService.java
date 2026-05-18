package com.uit.e_commerce_recommendation_engine.account.infrastructure.utility;

import com.uit.e_commerce_recommendation_engine.account.application.port.CsvService;
import com.uit.e_commerce_recommendation_engine.account.presentation.view.AccountUpload;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Component
public class ApacheCsvService implements CsvService {
    @Override
    public List<AccountUpload> toAccountUpload(InputStream inputStream) {
        try (InputStreamReader fileReader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
             // This is used for loading the whole stream into memory so that system does not need to retrieve over network anymore
             BufferedReader boostReader = new BufferedReader(fileReader)) {
            CSVFormat format = CSVFormat.DEFAULT.builder()
                    .setHeader()
                    .setSkipHeaderRecord(true)
                    .setIgnoreHeaderCase(true)
                    .setTrim(true)
                    .build();
            return CSVParser.parse(boostReader, format)
                    .stream()
                    .map(row -> new AccountUpload(
                            row.get("username"),
                            row.get("password"),
                            this.parseRoles(row.get("roles"))
                    ))
                    .toList();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to parse CSV file: " + e.getMessage());
        }
    }

    private List<String> parseRoles(String roles) {
        if (roles == null || roles.isBlank())
            return Collections.emptyList();
        return Arrays.asList(roles.split(","));
    }
}
