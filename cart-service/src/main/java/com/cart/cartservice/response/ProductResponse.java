package com.cart.cartservice.response;

import lombok.Data;

@Data
public class ProductResponse {
    private Long id;
    private String productName;
    private Double price;
}
