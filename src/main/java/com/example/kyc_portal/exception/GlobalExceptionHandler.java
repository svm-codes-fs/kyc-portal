package com.example.kyc_portal.exception;

import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * One central place that turns exceptions into clean JSON error responses
 * (400 / 404 / 409 / 500) instead of a raw stack trace.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // @Valid failed on a request body -> 400 with every wrong field
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fields = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> fields.putIfAbsent(e.getField(), e.getDefaultMessage()));
        return build(HttpStatus.BAD_REQUEST, "Validation failed", fields);
    }

    // Entity rules checked by Hibernate while saving (e.g. during update) -> 400
    @ExceptionHandler({ConstraintViolationException.class, TransactionSystemException.class})
    public ResponseEntity<ErrorResponse> handleEntityValidation(Exception ex) {
        Throwable cause = ex;
        while (cause != null && !(cause instanceof ConstraintViolationException)) {
            cause = cause.getCause();
        }
        if (cause instanceof ConstraintViolationException cve) {
            Map<String, String> fields = new LinkedHashMap<>();
            cve.getConstraintViolations()
                    .forEach(v -> fields.putIfAbsent(v.getPropertyPath().toString(), v.getMessage()));
            return build(HttpStatus.BAD_REQUEST, "Validation failed", fields);
        }
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Could not save the record", null);
    }

    @ExceptionHandler(KycNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(KycNotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), null);
    }

    @ExceptionHandler(DuplicateKycException.class)
    public ResponseEntity<ErrorResponse> handleDuplicate(DuplicateKycException ex) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), null);
    }

    @ExceptionHandler({IllegalArgumentException.class, DateTimeParseException.class,
            HttpMessageNotReadableException.class})
    public ResponseEntity<ErrorResponse> handleBadRequest(Exception ex) {
        String msg = (ex instanceof IllegalArgumentException) ? ex.getMessage() : "Invalid request data";
        return build(HttpStatus.BAD_REQUEST, msg, null);
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String message, Map<String, String> fields) {
        ErrorResponse body = new ErrorResponse(LocalDateTime.now(), status.value(),
                status.getReasonPhrase(), message, fields);
        return ResponseEntity.status(status).body(body);
    }
}
