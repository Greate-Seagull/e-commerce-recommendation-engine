package com.uit.e_commerce_recommendation_engine;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
@ConfigurationPropertiesScan
public class ECommerceRecommendationEngineApplication {

    public static void main(String[] args) {
        SpringApplication.run(ECommerceRecommendationEngineApplication.class, args);
    }

}
