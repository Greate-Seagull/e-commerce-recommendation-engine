package com.uit.web_server.security.scope;

import org.springframework.web.bind.annotation.RequestMethod;

import java.util.Map;
import java.util.Set;

public record CollectedEndpoints(
        Set<String> publicPaths,
        Map<String, Set<RequestMethod>> methodPaths
) {
}
