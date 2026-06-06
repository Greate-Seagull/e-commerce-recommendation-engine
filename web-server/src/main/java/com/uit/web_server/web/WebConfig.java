package com.uit.web_server.web;

import com.uit.web_server.account.presentation.utility.CurrentAccountResolver;
import com.uit.web_server.utils.fetching_strategy.page.SafePageableArgumentResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import org.springframework.web.client.RestClient;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

import static org.springframework.data.web.config.EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO;

@Configuration
@EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO)
public class WebConfig implements WebMvcConfigurer {
    private final CurrentAccountResolver currentAccountResolver;
    private final SafePageableArgumentResolver safePageableArgumentResolver;

    public WebConfig(
            CurrentAccountResolver currentAccountResolver,
            SafePageableArgumentResolver safePageableArgumentResolver
    ) {
        this.currentAccountResolver = currentAccountResolver;
        this.safePageableArgumentResolver = safePageableArgumentResolver;
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(this.currentAccountResolver);
        resolvers.add(this.safePageableArgumentResolver);
    }

    @Bean
    public RestClient restClient() {
        return RestClient.builder()
                .build();
    }
}
