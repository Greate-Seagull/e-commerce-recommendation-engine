package com.uit.web_server.utils.fetching_strategy.cursor;

public interface CursorSupplier {
    String getId();

    Object getCursor();
}
