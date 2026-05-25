package com.uit.e_commerce_recommendation_engine.security;

import com.uit.e_commerce_recommendation_engine.security.authentication.OptionalBearerTokenResolver;
import com.uit.e_commerce_recommendation_engine.security.authentication.OptionalJwtAuthenticationConverter;
import com.uit.e_commerce_recommendation_engine.security.authentication.OptionalJwtDecoder;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.spec.SecretKeySpec;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    private final String[] PUBLIC_ENDPOINTS = {
            "/public/**",
            "/v3/**", "/swagger-ui/**"
    };

    @Value("${app.token.secret}")
    private String secret;

    @Bean
    @Order(1)
    public SecurityFilterChain publicFilterChain(
            HttpSecurity http,
            @Qualifier("optionalJwtDecoder") JwtDecoder optionalJwtDecoder,
            @Qualifier("optionalAuthenticationConverter") Converter<Jwt, ? extends AbstractAuthenticationToken> optionalConverter
//            @Qualifier("optionalBearerTokenResolver") BearerTokenResolver optionalResolver
    ) {

        http
                .securityMatcher(PUBLIC_ENDPOINTS)
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(request ->
                        request.requestMatchers(PUBLIC_ENDPOINTS).permitAll()
                )
                .oauth2ResourceServer(oath2 ->
                        oath2 //.bearerTokenResolver(optionalResolver)
                                .jwt(jwtConfigurer ->
                                        jwtConfigurer.decoder(optionalJwtDecoder)
                                                .jwtAuthenticationConverter(optionalConverter)
                                )
                );
        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain apiFilterChain(HttpSecurity http) {
        http.csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(request ->
                        request.anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 ->
                        oauth2
                                .authenticationEntryPoint(((request, response, authException) -> {
                                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                                    response.setContentType("text/plain;charset=UTF-8");
                                    var cause = authException.getCause() == null ? authException : authException.getCause();
                                    response.getWriter().write(cause.getMessage());
                                }))
                                .jwt(jwtConfigurer ->
                                        jwtConfigurer.decoder(jwtDecoder())
                                                .jwtAuthenticationConverter(authenticationConverter())
                                )
                );
        return http.build();
    }

    @Bean(name = "authenticationConverter")
    public Converter<Jwt, AbstractAuthenticationToken> authenticationConverter() {
        JwtGrantedAuthoritiesConverter container = new JwtGrantedAuthoritiesConverter();
        container.setAuthorityPrefix("ROLE_");
        container.setAuthoritiesClaimName("roles");
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(container);
        return converter;
    }

    @Bean(name = "jwtDecoder")
    JwtDecoder jwtDecoder() {
        SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(), "HS256");
        return NimbusJwtDecoder.withSecretKey(secretKeySpec)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }

    @Bean(name = "optionalJwtDecoder")
    public JwtDecoder optionalJwtDecoder(@Qualifier("jwtDecoder") JwtDecoder jwtDecoder) {
        return new OptionalJwtDecoder(jwtDecoder);
    }

    @Bean(name = "optionalAuthenticationConverter")
    public Converter<Jwt, AbstractAuthenticationToken> optionalAuthenticationConverter(
            @Qualifier("authenticationConverter") JwtAuthenticationConverter authenticationConverter
    ) {
        return new OptionalJwtAuthenticationConverter(authenticationConverter);
    }

    //    @Bean(name = "optionalBearerTokenResolver")
    public BearerTokenResolver optionalBearerTokenResolver() {
        return new OptionalBearerTokenResolver(new DefaultBearerTokenResolver());
    }
}
