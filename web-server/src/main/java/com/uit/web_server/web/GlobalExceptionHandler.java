package com.uit.web_server.web;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 1. Lỗi validation (@Valid)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity handleValidationError(MethodArgumentNotValidException ex) {
        List<String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(err -> "- " + err.getField() + ": " + err.getDefaultMessage())
                .toList();

        String message = "Invalid fields:\n" + String.join("\n", errors);
        return ResponseEntity.badRequest().body(message);
    }

    // 2. Lỗi convert type (enum, Integer, ZonedDateTime, ...)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String message = String.format("Value '%s' is invalid for field '%s'. ",
                ex.getValue(), ex.getName());

        if (ex.getRequiredType() != null && ex.getRequiredType().isEnum()) {
            message += "Allowed fields: " + getEnumValues(ex.getRequiredType());
        }

        return ResponseEntity.badRequest().body(message);
    }

    @ExceptionHandler(AuthorizationDeniedException.class)
    public ResponseEntity handleAuthorizationDenied(AuthorizationDeniedException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
    }

    // Lỗi business logic
    @ExceptionHandler(AppException.class)
    public ResponseEntity handleAppException(AppException e) {
        return ResponseEntity.status(e.getHttpStatus())
                .body(e.getMessage());
    }

    // Lỗi chưa xác định
    @ExceptionHandler(Exception.class)
    public ResponseEntity handleServerError(Exception e) {
        // TODO: Log lỗi chi tiết ở đây (sentry, logback, ...)
        log.error("Unexpected error", e);

        return ResponseEntity.internalServerError()
                .body("Internal Server Error");
    }

    private String getEnumValues(Class<?> enumType) {
        return Arrays.stream(enumType.getEnumConstants())
                .map(Object::toString)
                .collect(Collectors.joining(", "));
    }
}
