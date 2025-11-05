// Add a global exception handler that formats ResponseStatusException into a JSON body
package com.yakir.orderstream.orders.api.exceptions;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final int MAX_MESSAGE_LENGTH = 200;
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);






    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        List<Map<String, String>> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(fe -> Map.of(
                        "field", fe.getField(),
                        "message", safe(fe.getDefaultMessage())
                ))
                .collect(Collectors.toList());

        Map<String, Object> body = Map.of(
                "status", HttpStatus.BAD_REQUEST.value(),
                "errors", errors
        );

        logger.info("Validation failed: {} errors", errors.size());
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, Object>> handleConstraintViolation(ConstraintViolationException ex) {
        List<Map<String, String>> errors = ex.getConstraintViolations()
                .stream()
                .map(v -> Map.of(
                        "field", extractField(v),
                        "message", safe(v.getMessage())
                ))
                .collect(Collectors.toList());

        Map<String, Object> body = Map.of(
                "status", HttpStatus.BAD_REQUEST.value(),
                "errors", errors
        );

        logger.info("Constraint violations: {} errors", errors.size());
        return ResponseEntity.badRequest().body(body);
    }

    private String extractField(ConstraintViolation<?> v) {
        String path = v.getPropertyPath() == null ? "value" : v.getPropertyPath().toString();
        int lastDot = path.lastIndexOf('.');
        return (lastDot >= 0) ? path.substring(lastDot + 1) : path;
    }

    private String safe(String msg) {
        if (msg == null || msg.isBlank()) return "Invalid value";
        String trimmed = msg.trim();
        if (trimmed.length() > MAX_MESSAGE_LENGTH) {
            return trimmed.substring(0, MAX_MESSAGE_LENGTH) + "...";
        }
        return trimmed;
    }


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

//    @ExceptionHandler(Exception.class)
//    public ResponseEntity<Map<String, Object>> handleOtherExceptions(Exception ex) {
//        logger.error("Unhandled exception", ex);
//        Map<String, Object> body = Map.of(
//                "status", 500,
//                "error", "Internal Server Error",
//                "message", ex.getMessage() != null ? ex.getMessage() : "Unexpected error"
//        );
//        return ResponseEntity.status(500).body(body);
//    }
}

