package com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.page;

import org.jspecify.annotations.Nullable;
import org.springframework.core.MethodParameter;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Component
public class SafePageableArgumentResolver implements HandlerMethodArgumentResolver {
    private final PageableHandlerMethodArgumentResolver delegate = new PageableHandlerMethodArgumentResolver();

    private final Map<Class<?>, Set<String>> allowedFieldsCache = new ConcurrentHashMap<>();
    private final Map<Class<?>, Sort> defaultSortsCache = new ConcurrentHashMap<>();

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return Pageable.class.equals(parameter.getParameterType());
    }

    @Override
    public @Nullable Object resolveArgument(MethodParameter parameter, @Nullable ModelAndViewContainer mavContainer, NativeWebRequest webRequest, @Nullable WebDataBinderFactory binderFactory) throws Exception {
        Pageable pageable = this.delegate.resolveArgument(parameter, mavContainer, webRequest, binderFactory);

        SortableEntity sortableEntity = parameter.getMethodAnnotation(SortableEntity.class);
        if (sortableEntity == null)
            return pageable;
        Class<?> clazz = sortableEntity.value();
        Set<String> allowedFields = this.allowedFieldsCache.computeIfAbsent(clazz, this::resolveAllowedFields);
        Sort defaultSort = this.defaultSortsCache.computeIfAbsent(clazz, this::resolveDefautSort);
        Sort sort = this.buildSafeSort(pageable.getSort(), allowedFields, defaultSort);
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
    }

    private Sort resolveDefautSort(Class<?> aClass) {
        Field defaultField = Arrays.stream(aClass.getDeclaredFields())
                .filter(field -> field.isAnnotationPresent(SortableField.class))
                .filter(field -> field.getAnnotation(SortableField.class).isDefault())
                .reduce((field1, field2) -> {
                    throw new IllegalArgumentException(aClass.getSimpleName() + ": chỉ được 1 defaultSort = true");
                })
                .orElseThrow(() -> new IllegalArgumentException(aClass.getSimpleName() + ": phải có đúng 1 defaultSort = true"));

        return Sort.by(Sort.Direction.ASC, defaultField.getName());
    }

    private Sort buildSafeSort(Sort sort, Set<String> allowedFields, Sort defaultSort) {
        if (sort.isUnsorted())
            return defaultSort;

        List<Sort.Order> validOrders = sort.stream()
                .filter(order -> allowedFields.contains(order.getProperty()))
                .toList();

        if (validOrders.isEmpty())
            return defaultSort;

        return Sort.by(validOrders);
    }

    private Set<String> resolveAllowedFields(Class<?> value) {
        return Arrays.stream(value.getDeclaredFields())
                .filter(field -> field.isAnnotationPresent(SortableField.class))
                .map(Field::getName)
                .collect(Collectors.toSet());
    }
}
