package com.orderservice.response;

import com.orderservice.model.OrderStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class  OrderResponse {
    private Long userId;
    private Long orderId;
    private Double totalPrice;
    private OrderStatus orderStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<OrderItemResponse> orderItemResponse;
}
