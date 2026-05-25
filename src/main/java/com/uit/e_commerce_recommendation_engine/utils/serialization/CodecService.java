package com.uit.e_commerce_recommendation_engine.utils.serialization;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Base64;
import java.util.Optional;
import java.util.function.Supplier;

@Component
@Slf4j
public class CodecService {
    private final ObjectMapper mapper;

    public CodecService(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    public <O> O decode(String token, Class<O> type, Supplier<O> fallback) throws IOException {
        if (token == null || token.isBlank())
            return fallback.get();
        byte[] bytes = Base64.getUrlDecoder().decode(token);
        return this.mapper.readValue(bytes, type);
    }

    public <O> Optional<O> decode(String token, Class<O> type) {
        if (token == null || token.isBlank())
            return Optional.empty();
        try {
            return decodeCore(token, type);
        } catch (Exception e) {
            log.warn(e.getMessage());
            return Optional.empty();
        }
    }

    private <O> @NonNull Optional<O> decodeCore(String token, Class<O> type) throws IOException {
        byte[] bytes = Base64.getUrlDecoder().decode(token);
        return Optional.of(this.mapper.readValue(bytes, type));
    }

    public <T> String encode(T object) throws JsonProcessingException {
        byte[] bytes = this.mapper.writeValueAsBytes(object);
        return Base64.getUrlEncoder().encodeToString(bytes);
    }
}
