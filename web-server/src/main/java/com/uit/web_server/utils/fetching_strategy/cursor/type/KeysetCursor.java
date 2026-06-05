package com.uit.web_server.utils.fetching_strategy.cursor.type;

public record KeysetCursor(
        String id,
        float score
) implements Cursor {
}
