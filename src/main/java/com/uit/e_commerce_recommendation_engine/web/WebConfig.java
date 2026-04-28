package com.uit.e_commerce_recommendation_engine.web;

import com.uit.e_commerce_recommendation_engine.account.presentation.utility.CurrentAccountResolver;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

import static org.springframework.data.web.config.EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO;

@Configuration
@EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO)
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
