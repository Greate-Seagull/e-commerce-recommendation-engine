package com.uit.web_server.product.application.port;

import java.util.Collection;

public interface FallbackService<T> {
    Collection<T> complement(int size);
}
