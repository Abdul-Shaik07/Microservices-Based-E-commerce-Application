package com.cart.cartservice.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ProductItemsNotFoundException.class)
    public ResponseEntity<ErrorResponseMessage> getProductItemsNotFound(ProductItemsNotFoundException productItemsNotFoundException) {
        return ResponseEntity.status(404).body(new ErrorResponseMessage(productItemsNotFoundException.getMessage(), "NOT_FOUND"));
    }

    @ExceptionHandler(UserIdNotFoundException.class)
    public ResponseEntity<ErrorResponseMessage> getUserIdNotFoundException(UserIdNotFoundException userIdNotFoundException) {
        return ResponseEntity.status(404).body(new ErrorResponseMessage(userIdNotFoundException.getMessage(), "NOT_FOUND"));
    }
    @ExceptionHandler(ProductFallBackException.class)
    public ResponseEntity<ErrorResponseMessage> getProductFallBackException(ProductFallBackException productFallBackException) {
        return ResponseEntity.status(404).body(new ErrorResponseMessage(productFallBackException.getMessage(), "NOT_FOUND"));
    }
}
