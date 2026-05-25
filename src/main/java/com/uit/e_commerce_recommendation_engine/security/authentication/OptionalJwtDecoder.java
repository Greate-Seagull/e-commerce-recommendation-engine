package com.uit.e_commerce_recommendation_engine.security.authentication;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

@Slf4j
public class OptionalJwtDecoder implements JwtDecoder {
    private final JwtDecoder delegate;

    public OptionalJwtDecoder(JwtDecoder jwtDecoder) {
        this.delegate = jwtDecoder;
    }

    @Override
    public Jwt decode(String token) throws JwtException {
        // If token is null, oauth2 does not call decoder
        try {
            var temp = delegate.decode(token);
            log.info(temp.toString());
            return temp;
        } catch (JwtException e) {
            // Swallow exception cho public optional endpoints
            return null;
        }
    }
}
