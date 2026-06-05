package com.uit.web_server.utils.fetching_strategy.cursor.iterator;

import com.uit.web_server.utils.fetching_strategy.cursor.type.Cursor;

import java.util.Iterator;

public interface CursorTrackingIterator<T> extends Iterator<T> {
    Cursor getCursor();
}

