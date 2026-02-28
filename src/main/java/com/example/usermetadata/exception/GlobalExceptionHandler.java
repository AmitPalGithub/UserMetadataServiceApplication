package com.example.usermetadata.exception;


import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {


    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(MethodArgumentNotValidException ex){
        String requestId  = UUID.randomUUID().toString();
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        Map<String, Object> response = new HashMap<>();
        response.put("requestId", requestId);
        response.put("status", "VALIDATION_ERROR");
        response.put("errors", errors);

        log.error("Validation error - Request ID: {} - Errors: {}", requestId, errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }


    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntimeException(RuntimeException ex){
        String requestId = UUID.randomUUID().toString();
        Map<String, Object> response = new HashMap<>();
        response.put("requestId", requestId);
        response.put("status", "error");
        response.put("message", ex.getMessage());

        log.error("Runtime error - Request ID: {} - Errors: {}", requestId, ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }


    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex){
        String requestId = UUID.randomUUID().toString();
        Map<String, Object> response = new HashMap<>();
        response.put("requestId", requestId);
        response.put("status", "ERROR");
        response.put("message", "An unexpected error occurred");

        log.error("Unexpected error - Request ID: {} - Errors: {}", requestId, ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}
