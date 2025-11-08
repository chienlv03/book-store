package com.chien.inventoryservice.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(InventoryNotFoundException.class)
    public ResponseEntity<?> handleInventoryNotFound(InventoryNotFoundException ex) {
        return ResponseEntity.status(404).body(
                new ErrorResponse("INVENTORY_NOT_FOUND", ex.getMessage())
        );
    }

    record ErrorResponse(String code, String message) {}
}
