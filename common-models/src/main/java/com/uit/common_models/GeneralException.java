package com.uit.common_models;

import java.util.List;

public class GeneralException extends Exception {
    public GeneralException(List<String> errors) {
        super("Argument validation failed:\n" +
                String.join("\n", errors)
        );
    }
}
