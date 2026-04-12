package com.orderservice.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CartFallBackException.class)
    public ResponseEntity<ErrorResponseMessage> getCartFallBackException(CartFallBackException cartFallBackException) {
        return ResponseEntity.status(404).body(new ErrorResponseMessage(cartFallBackException.getMessage(), "NOT_FOUND"));
    }

    @ExceptionHandler(ProductOutOfStockException.class)
    public ResponseEntity<ErrorResponseMessage> productOutOfStockException(ProductOutOfStockException productOutOfStockException) {
        return ResponseEntity.status(404).body(new ErrorResponseMessage(productOutOfStockException.getMessage(), "NOT_FOUND"));
    }

}
