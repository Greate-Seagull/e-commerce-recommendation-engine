package com.uit.e_commerce_recommendation_engine.account.infrastructure.utility;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.uit.e_commerce_recommendation_engine.account.domain.Role;
import com.uit.e_commerce_recommendation_engine.account.application.port.TokenService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Set;

@Component
public class NimbusTokenService implements TokenService {
    @Value("${app.token.secret}")
    private String secret;
    @Value("${app.token.expiry}")
    private int expiryInHour;

    @Override
    public String generate(String accountId, Set<Role> roles) {
        JWSHeader header = new JWSHeader(JWSAlgorithm.HS256);
        Instant expiry = Instant.now().plus(expiryInHour, ChronoUnit.HOURS);
        JWTClaimsSet claim = new JWTClaimsSet.Builder()
                .claim("accountId", accountId)
                .claim("roles", roles)
                .expirationTime(Date.from(expiry))
                .build();
        Payload payload = new Payload(claim.toJSONObject());
        JWSObject object = new JWSObject(header, payload);

        try {
            object.sign(new MACSigner(secret));
            return object.serialize();
        } catch (JOSEException e) {
            throw new RuntimeException(e);
        }
    }
}
