package com.orderservice.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class OrderItemEvent {
    private Long productId;
    private String productName;
    private String description;
    private Double price;
    private Integer quantity;
    private String size;
}
