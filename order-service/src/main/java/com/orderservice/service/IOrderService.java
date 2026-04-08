package com.orderservice.service;

//import com.orderservice.dto.PlaceOrderRequest;
import com.orderservice.dto.OrderStatusRequest;
import com.orderservice.response.OrderResponse;
import org.springframework.data.domain.Page;

import java.util.List;

public interface IOrderService {
    OrderResponse placeOrder(Long userId, String email);
    List<OrderResponse> getOrdersByUserId(Long userId);
    OrderResponse getOrderDetailsByOrderId(Long orderId);
    OrderResponse cancelOrder(Long orderId, Long userId);
//    Page<OrderResponse> getOrdersByPaginationWithUserId(Long userId, int page, int size);
}
