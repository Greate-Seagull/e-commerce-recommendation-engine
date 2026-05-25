package com.uit.e_commerce_recommendation_engine.product.application.port;

import java.util.Collection;

public interface FallbackService<T> {
    Collection<T> complement(int size);
}
