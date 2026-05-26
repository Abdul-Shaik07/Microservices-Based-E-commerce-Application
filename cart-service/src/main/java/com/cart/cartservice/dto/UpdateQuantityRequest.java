package com.cart.cartservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateQuantityRequest {
//    private Long userId;
    private Long productId;
    private Integer quantity;
    private String size;
}
