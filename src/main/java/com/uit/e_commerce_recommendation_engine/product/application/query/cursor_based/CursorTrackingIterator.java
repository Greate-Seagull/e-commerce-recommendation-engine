package com.uit.e_commerce_recommendation_engine.product.application.query.cursor_based;

import java.util.Iterator;

public class CursorTrackingIterator<T extends CursorSupplier> implements Iterator<T> {
    private final Cursor cursor;
    private final Iterator<T> iterator;

    public CursorTrackingIterator(Cursor cursor, Iterator<T> iterator) {
        this.cursor = cursor;
        this.iterator = iterator;
    }

    @Override
    public boolean hasNext() {
        return iterator.hasNext();
    }

    @Override
    public T next() {
        final T item = iterator.next();
        cursor.update(item.getCursor());
        return item;
    }

    public Cursor getCursor() {
        return this.cursor;
    }
}
