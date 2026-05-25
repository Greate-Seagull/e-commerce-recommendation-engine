package com.uit.e_commerce_recommendation_engine.security.authentication;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;

//@Component
public class OptionalBearerTokenResolver implements BearerTokenResolver {
    private final DefaultBearerTokenResolver delegate;

    public OptionalBearerTokenResolver(DefaultBearerTokenResolver delegate) {
        this.delegate = delegate;
    }

    @Override
    public String resolve(HttpServletRequest request) {
        try {
            return delegate.resolve(request);
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return null;
        }
    }
}
