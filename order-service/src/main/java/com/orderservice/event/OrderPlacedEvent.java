package com.orderservice.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class OrderPlacedEvent {

    private Long orderId;
    private Long userId;
    private Double totalAmount;
    private LocalDateTime createdAt;
    private String email;
    private String username;
    private List<OrderItemEvent> orderItemEvents;
    private DeliveryAddressEvent deliveryAddressEvent;
}
