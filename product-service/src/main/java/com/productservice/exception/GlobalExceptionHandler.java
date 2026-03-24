package com.productservice.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ProductIdNotFoundException.class)
    public ResponseEntity<ErrorResponseMessage> productIdNotFoundException(ProductIdNotFoundException productIdNotFoundException) {
        return ResponseEntity.status(404).body(new ErrorResponseMessage(productIdNotFoundException.getMessage(), "NOT_FOUND"));
    }

    @ExceptionHandler(ProductNameNotFoundException.class)
    public ResponseEntity<ErrorResponseMessage> productNameNotFoundException(ProductNameNotFoundException productNameNotFoundException) {
        return ResponseEntity.status(404).body(new ErrorResponseMessage(productNameNotFoundException.getMessage(), "NOT_FOUND"));
    }

    @ExceptionHandler(ProductsNotFoundException.class)
    public ResponseEntity<ErrorResponseMessage> productsNotFoundException(ProductsNotFoundException productsNotFoundException) {
        return ResponseEntity.status(404).body(new ErrorResponseMessage(productsNotFoundException.getMessage(), "NOT_FOUND"));
    }

    @ExceptionHandler(ProductsNotFoundByCategoryException.class)
    public ResponseEntity<ErrorResponseMessage> productsNotFoundByCategoryException(ProductsNotFoundByCategoryException productsNotFoundByCategoryException) {
        return ResponseEntity.status(404).body(new ErrorResponseMessage(productsNotFoundByCategoryException.getMessage(), "NOT_FOUND"));
    }

    @ExceptionHandler(ProductPriceIsLessThanZeroException.class)
    public ResponseEntity<ErrorResponseMessage> productPriceIsLessThanZeroException(ProductPriceIsLessThanZeroException productPriceIsLessThanZeroException) {
        return ResponseEntity.status(400).body(new ErrorResponseMessage(productPriceIsLessThanZeroException.getMessage(), "BAD_REQUEST"));
    }

    @ExceptionHandler(ProductIsDeletedException.class)
    public ResponseEntity<ErrorResponseMessage> productIsDeletedException(ProductIsDeletedException productIsDeletedException) {
        return ResponseEntity.status(404).body(new ErrorResponseMessage(productIsDeletedException.getMessage(), "NOT_FOUND"));
    }
}
