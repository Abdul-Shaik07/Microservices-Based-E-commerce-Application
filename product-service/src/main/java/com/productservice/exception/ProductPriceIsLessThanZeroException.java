package com.productservice.exception;

public class ProductPriceIsLessThanZeroException extends RuntimeException {
    public ProductPriceIsLessThanZeroException(String message) {
        super(message);
    }
}
