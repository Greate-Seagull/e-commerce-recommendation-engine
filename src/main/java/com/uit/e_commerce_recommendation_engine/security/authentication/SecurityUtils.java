package com.uit.e_commerce_recommendation_engine.security.authentication;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Optional;

public class SecurityUtils {
    public static String getRequiredAccountId() {
        return getAccountId()
                .orElseThrow(() -> new IllegalArgumentException("User muse be signed in"));
    }

    public static String getRequiredAccountId(@AuthenticationPrincipal Jwt jwt) {
        return jwt.getClaimAsString("accountId");
    }

    public static Optional<String> getAccountId() {
        var securedAuthentication = SecurityContextHolder.getContext().getAuthentication();
        if (securedAuthentication != null &&
                securedAuthentication.getPrincipal() instanceof Jwt claims) {
            return Optional.ofNullable(claims.getClaimAsString("accountId"));
        }
        return Optional.empty();
    }
}
