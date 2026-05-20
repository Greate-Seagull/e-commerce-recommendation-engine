package com.uit.e_commerce_recommendation_engine.web;

public class AppException extends RuntimeException {
    private int httpStatusCode = 400;

    public AppException(String message) {
        super(message);
    }

    public AppException(int httpStatusCode, String message) {
        super(message);
        this.httpStatusCode = httpStatusCode;
    }

    public int getHttpStatus() {
        return this.httpStatusCode;
    }
}
