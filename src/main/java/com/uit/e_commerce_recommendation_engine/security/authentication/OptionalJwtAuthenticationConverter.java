package com.uit.e_commerce_recommendation_engine.security.authentication;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.oauth2.jwt.Jwt;

public class OptionalJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {
    private final Converter<Jwt, AbstractAuthenticationToken> delegate;

    public OptionalJwtAuthenticationConverter(Converter<Jwt, AbstractAuthenticationToken> delegate) {
        this.delegate = delegate;
    }

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        if (jwt == null)
            return new AnonymousAuthenticationToken(
                    "anonymousKey",
                    "anonymousUser",
                    AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS")
            );
        return this.delegate.convert(jwt);
    }
}
