package com.orderservice.response;

import lombok.Data;

@Data
public class OrderItemResponse {
    private Long productId;
    private String productName;
    private String description;
    private Double price;
    private Integer quantity;
    private String size;
}
