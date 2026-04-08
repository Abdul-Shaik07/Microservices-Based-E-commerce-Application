package com.cart.cartservice.exception;

public class ProductFallBackException extends RuntimeException {
    public ProductFallBackException(String message) {
        super(message);
    }
}
