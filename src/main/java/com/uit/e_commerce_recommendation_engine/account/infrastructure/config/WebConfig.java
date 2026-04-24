package com.uit.e_commerce_recommendation_engine.account.infrastructure.config;

import com.uit.e_commerce_recommendation_engine.account.presentation.utility.CurrentAccountResolver;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    private final CurrentAccountResolver currentAccountResolver;

    public WebConfig(CurrentAccountResolver currentAccountResolver) {
        this.currentAccountResolver = currentAccountResolver;
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(this.currentAccountResolver);
    }
}
