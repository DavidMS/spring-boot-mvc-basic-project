package com.example.store.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;

// FIX #9: Centralized exception handling with @RestControllerAdvice.
// All controllers are now free of try/catch blocks. Exceptions propagate naturally
// and are mapped to appropriate HTTP responses here.
//
// MISTAKE #9 was: each controller method had its own catch (Exception e) block,
// which silenced the real error and always returned the same status code regardless
// of what actually went wrong.

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Handles ResponseStatusException thrown by services (e.g., 404 from orElseThrow).
    // FIX #7 (continued): Services throw ResponseStatusException with a meaningful message;
    // this handler converts it to the correct HTTP status and a readable JSON body.
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> handleResponseStatus(ResponseStatusException ex) {
        Map<String, String> body = new HashMap<>();
        body.put("error", ex.getReason() != null ? ex.getReason() : ex.getMessage());
        return ResponseEntity.status(ex.getStatusCode()).body(body);
    }

    // Handles @Valid validation failures.
    // FIX #1 (continued): When a request body fails validation, each field error is
    // collected and returned as a structured 400 response instead of crashing silently.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new HashMap<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(fe.getField(), fe.getDefaultMessage());
        }
        Map<String, Object> body = new HashMap<>();
        body.put("error", "Validation failed");
        body.put("details", fieldErrors);
        return ResponseEntity.badRequest().body(body);
    }

    // Catch-all for unexpected errors — returns 500 with a message instead of a blank page.
    // MISTAKE #9 was: catch (Exception e) inside each controller method, mapping everything
    // to 404 regardless of the real cause. Now only truly unexpected errors reach here
    // and they return 500 with the actual message visible for debugging.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGeneric(Exception ex) {
        Map<String, String> body = new HashMap<>();
        body.put("error", "Internal server error");
        body.put("message", ex.getMessage());
        return ResponseEntity.internalServerError().body(body);
    }
}
