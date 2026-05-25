package com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.cursor.iterator;

import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.cursor.type.Cursor;

import java.util.Collections;
import java.util.Iterator;

public class CursorizedIterator<T> implements CursorTrackingIterator<T> {

    private final Iterator<Cursorized<T>> iterator;
    private Cursor cursor;

    public CursorizedIterator(Iterator<Cursorized<T>> iterator, Cursor current) {
        this.iterator = iterator;
        this.cursor = current;
    }

    public static <T> CursorTrackingIterator<T> empty(Cursor cursor) {
        return new CursorizedIterator<>(
                Collections.emptyIterator(),
                cursor
        );
    }

    @Override
    public Cursor getCursor() {
        return this.cursor;
    }

    @Override
    public boolean hasNext() {
        return this.iterator.hasNext();
    }

    @Override
    public T next() {
        var result = this.iterator.next();
        this.cursor = result.cursor();
        return result.data();
    }
}
