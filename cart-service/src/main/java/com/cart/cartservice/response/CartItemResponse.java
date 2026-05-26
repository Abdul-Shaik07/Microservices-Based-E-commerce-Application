package com.cart.cartservice.response;

import lombok.Data;

@Data
public class CartItemResponse {
    private Long productId;
    private String productName;
    private String description;
    private Double price;
    private Integer quantity;
    private String size;
}
