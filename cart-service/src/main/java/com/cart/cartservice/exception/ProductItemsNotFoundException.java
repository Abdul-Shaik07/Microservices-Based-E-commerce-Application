package com.cart.cartservice.exception;

public class ProductItemsNotFoundException extends RuntimeException {

    public ProductItemsNotFoundException(String message) {
        super(message);
    }
}
