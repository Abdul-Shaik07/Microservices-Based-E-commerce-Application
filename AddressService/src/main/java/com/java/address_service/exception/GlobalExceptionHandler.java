package com.java.address_service.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponseMessage> userNotFoundException(UserNotFoundException userNotFoundException) {
        return ResponseEntity.status(404).body(new ErrorResponseMessage(userNotFoundException.getMessage(), "NOT_FOUND"));
    }

    @ExceptionHandler(AddressNotFoundException.class)
    public ResponseEntity<ErrorResponseMessage> addressNotFoundException(AddressNotFoundException addressNotFoundException) {
        return ResponseEntity.status(404).body(new ErrorResponseMessage(addressNotFoundException.getMessage(), "NOT_FOUND"));
    }




}
