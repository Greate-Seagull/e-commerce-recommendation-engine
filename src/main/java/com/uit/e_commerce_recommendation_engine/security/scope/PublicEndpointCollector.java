package com.uit.e_commerce_recommendation_engine.security.scope;

import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Component
public class PublicEndpointCollector implements ApplicationListener<ContextRefreshedEvent> {
    private final RequestMappingHandlerMapping handlerMapping;

    Set<String> publicPaths = new HashSet<>();
    Map<HttpMethod, Set<String>> methodPaths = new HashMap<>();

    public PublicEndpointCollector(RequestMappingHandlerMapping handlerMapping) {
        this.handlerMapping = handlerMapping;
    }

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        collect();
    }

    private void collect() {
        CollectedEndpoints all = this.collectAllEndpoints(this.handlerMapping.getHandlerMethods());
        CollectedEndpoints publics = this.collectPublicEndpoints(this.handlerMapping.getHandlerMethods());
        CollectedEndpoints normalized = this.normalize(all, publics);
        this.publicPaths = normalized.publicPaths();
        this.methodPaths = this.transform(normalized.methodPaths());
    }

    private Map<HttpMethod, Set<String>> transform(Map<String, Set<RequestMethod>> methodPaths) {
        Map<HttpMethod, Set<String>> result = new HashMap<>();
        for (var entry : methodPaths.entrySet()) {
            for (var method : entry.getValue()) {
                result.computeIfAbsent(method.asHttpMethod(), k -> new HashSet<>())
                        .add(entry.getKey());
            }
        }
        return result;
    }

    private CollectedEndpoints normalize(CollectedEndpoints all, CollectedEndpoints publics) {
        Set<String> completePublicPatterns = new HashSet<>(publics.publicPaths());
        Map<String, Set<RequestMethod>> methodPatterns = new HashMap<>();
        for (final var publicPattern : publics.methodPaths().keySet()) {
            final var publicMethods = publics.methodPaths().get(publicPattern);
            final var methods = all.methodPaths().get(publicPattern);
            if (publicMethods.equals(methods))
                completePublicPatterns.add(publicPattern);
            else
                methodPatterns.put(publicPattern, methods);
        }
        return new CollectedEndpoints(completePublicPatterns, methodPatterns);
    }

    private CollectedEndpoints collectPublicEndpoints(Map<RequestMappingInfo, HandlerMethod> handlerMethods) {
        Map<String, Set<RequestMethod>> methodPaths = new HashMap<>();
        Set<String> publicPaths = new HashSet<>();

        handlerMethods.forEach(
                (mappingInfo, method) ->
                {
                    if (method.hasMethodAnnotation(PublicEndpoint.class))
                        this.collect(mappingInfo, publicPaths, methodPaths);
                }
        );

        return new CollectedEndpoints(publicPaths, methodPaths);
    }

    private CollectedEndpoints collectAllEndpoints(Map<RequestMappingInfo, HandlerMethod> handlerMethods) {
        Map<String, Set<RequestMethod>> methodPaths = new HashMap<>();
        Set<String> publicPaths = new HashSet<>();

        handlerMethods.forEach(
                (mappingInfo, method) -> this.collect(mappingInfo, publicPaths, methodPaths)
        );

        return new CollectedEndpoints(publicPaths, methodPaths);
    }

    private void collect(RequestMappingInfo mappingInfo, Set<String> publicPaths, Map<String, Set<RequestMethod>> methodPaths) {
        Set<String> patterns = mappingInfo.getPatternValues();
        Set<RequestMethod> methods = mappingInfo.getMethodsCondition().getMethods();
        for (final var pattern : patterns) {
            if (methods.isEmpty())
                publicPaths.add(pattern);
            else
                methodPaths.computeIfAbsent(pattern, k -> new HashSet<>())
                        .addAll(methods);
        }
    }

    public String[] getPublicEndpoints() {
        return null;
    }
}
