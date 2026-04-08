package com.orderservice.exception;

public class CartFallBackException extends RuntimeException {
    public CartFallBackException(String message) {
        super(message);
    }
}
