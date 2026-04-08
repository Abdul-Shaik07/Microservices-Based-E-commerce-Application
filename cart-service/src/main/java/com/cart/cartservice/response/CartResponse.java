package com.cart.cartservice.response;

import lombok.Data;

import java.util.List;

@Data
public class CartResponse {
    private Long id;
    private Long userId;
    private Double totalPrice;
    private List<CartItemResponse> cartItemResponse;
}
