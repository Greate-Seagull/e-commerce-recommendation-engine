//package com.uit.e_commerce_recommendation_engine.account.infrastructure.utility;
//
//import com.opencsv.CSVReader;
//import com.opencsv.bean.CsvToBeanBuilder;
//import com.opencsv.bean.HeaderColumnNameMappingStrategy;
//import com.uit.e_commerce_recommendation_engine.account.presentation.view.AccountUpload;
//import com.uit.e_commerce_recommendation_engine.account.application.port.CsvService;
//import org.springframework.stereotype.Component;
//
//import java.io.BufferedReader;
//import java.io.InputStream;
//import java.io.InputStreamReader;
//import java.io.Reader;
//import java.nio.charset.StandardCharsets;
//import java.util.List;
//
//public class OpenCsvService implements CsvService {
//    @Override
//    public List<AccountUpload> toAccountUpload(InputStream inputStream) {
//
//        try (InputStreamReader fileReader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
//             // This is used for loading the whole stream into memory so that system does not need to retrieve over network anymore
//             BufferedReader boostReader = new BufferedReader(fileReader);
//             CSVReader csvReader = new CSVReader(boostReader))
//        {
//            HeaderColumnNameMappingStrategy<AccountUpload> strategy = new HeaderColumnNameMappingStrategy<>();
//            strategy.setType(AccountUpload.class);
//
//            return new CsvToBeanBuilder<AccountUpload>(csvReader)
//                    .withMappingStrategy(strategy)
//                    .withType(AccountUpload.class)
//                    .withIgnoreLeadingWhiteSpace(true)
//                    .build()
//                    .parse();
//        }
//        catch (Exception e) {
//            throw new IllegalStateException("Failed to parse CSV file: " + e.getMessage());
//        }
//    }
//}
