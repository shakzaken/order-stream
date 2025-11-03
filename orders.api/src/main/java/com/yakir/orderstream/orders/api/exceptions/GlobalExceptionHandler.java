// Add a global exception handler that formats ResponseStatusException into a JSON body
package com.yakir.orderstream.orders.api.exceptions;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> handleResponseStatusException(ResponseStatusException ex) {
        // Ensure the client receives the status code and the message/reason
        String message = ex.getReason();
        if (message == null || message.isEmpty()) {
            // fallback to the exception message
            message = ex.getMessage();
        }

        Map<String, Object> body = Map.of(
                "status", ex.getStatusCode().value(),
                "message", message
        );

        logger.debug("Handling ResponseStatusException: {} {}", ex.getStatusCode(), message);
        return ResponseEntity.status(ex.getStatusCode()).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleOtherExceptions(Exception ex) {
        logger.error("Unhandled exception", ex);
        Map<String, Object> body = Map.of(
                "status", 500,
                "error", "Internal Server Error",
                "message", ex.getMessage() != null ? ex.getMessage() : "Unexpected error"
        );
        return ResponseEntity.status(500).body(body);
    }
}

