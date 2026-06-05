package com.uit.web_server.utils.fetching_strategy.cursor.iterator;

import com.uit.web_server.utils.fetching_strategy.cursor.type.Cursor;

public record Cursorized<T>(
        T data,
        Cursor cursor
) {
}
