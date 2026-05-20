package com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.page;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface SortableEntity {
    Class<?> value();
}
