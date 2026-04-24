package com.uit.e_commerce_recommendation_engine.account.presentation.utility;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

public class SecurityUtils {
    public static String currentAccountId() {
        Jwt claims = (Jwt) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();
        return claims.getClaimAsString("accountId");
    }
}
