package com.lab.aigateway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.server.ServerWebInputException;
import org.springframework.core.codec.DecodingException;
import org.springframework.http.converter.HttpMessageNotReadableException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Handles @Valid failures (WebFlux)
    @ExceptionHandler(WebExchangeBindException.class)
    public ResponseEntity<String> handleValidation(WebExchangeBindException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .findFirst()
                .orElse("Validation error");
        return ResponseEntity.badRequest().body("{ \"error\": \"" + message + "\" }");
    }

    // Handles @Valid failures (Spring MVC)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<String> handleMvcValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .findFirst()
                .orElse("Validation error");
        return ResponseEntity.badRequest().body("{ \"error\": \"" + message + "\" }");
    }

    // Handles missing request body (Spring MVC/WebFlux)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<String> handleMissingBody(HttpMessageNotReadableException ex) {
        if (ex.getMessage() != null && ex.getMessage().contains("Required request body is missing")) {
            return ResponseEntity.badRequest().body("{ \"error\": \"Request body is required\" }");
        }
        return ResponseEntity.badRequest().body("{ \"error\": \"Invalid request body format\" }");
    }

    // Handles missing request body and other input errors
    @ExceptionHandler(ServerWebInputException.class)
    public ResponseEntity<String> handleBadRequest(ServerWebInputException ex) {
        String reason = ex.getReason();
        String message = ex.getMessage();

        if ((reason != null && reason.contains("Required request body is missing")) ||
            (message != null && message.contains("Required request body is missing"))) {
            return ResponseEntity.badRequest().body("{ \"error\": \"Request body is required\" }");
        }
        return ResponseEntity.badRequest().body("{ \"error\": \"Invalid request format\" }");
    }

    // Handles decoding issues
    @ExceptionHandler(DecodingException.class)
    public ResponseEntity<String> handleDecodingException(DecodingException ex) {
        return ResponseEntity.badRequest().body("{ \"error\": \"Invalid request body format\" }");
    }

    // Catch-all
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleGeneral(Exception ex) {

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("{ \"error\": \"" + ex.getMessage() + "\" }");
    }
}
