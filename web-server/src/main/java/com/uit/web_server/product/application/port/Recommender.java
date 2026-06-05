package com.uit.web_server.product.application.port;

import com.uit.web_server.utils.fetching_strategy.cursor.iterator.CursorTrackingIterator;
import com.uit.web_server.utils.fetching_strategy.cursor.type.Cursor;

import java.util.Optional;

public interface Recommender<T> {
    CursorTrackingIterator<T> retrieve(Optional<String> accountId, Cursor cursor, int size);
}
