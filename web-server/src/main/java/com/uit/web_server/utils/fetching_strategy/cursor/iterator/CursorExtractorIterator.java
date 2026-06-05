package com.uit.web_server.utils.fetching_strategy.cursor.iterator;

import com.uit.web_server.utils.fetching_strategy.cursor.type.Cursor;

import java.util.Iterator;

public class CursorExtractorIterator<T> implements CursorTrackingIterator<T> {
    private final Iterator<T> iterator;
    private final CursorExtractor<T> extractor;
    private Cursor cursor;

    public CursorExtractorIterator(Cursor cursor, Iterator<T> iterator, CursorExtractor<T> extractor) {
        this.cursor = cursor;
        this.iterator = iterator;
        this.extractor = extractor;
    }

    @Override
    public boolean hasNext() {
        return iterator.hasNext();
    }

    @Override
    public T next() {
        final T item = iterator.next();
        this.cursor = this.extractor.extract(item);
        return item;
    }

    public Cursor getCursor() {
        return this.cursor;
    }

    @FunctionalInterface
    public interface CursorExtractor<T> {
        Cursor extract(T supplier);
    }
}
