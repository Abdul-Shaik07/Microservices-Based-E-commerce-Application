package com.orderservice.service;

import com.orderservice.dto.PlaceOrderRequest;
import com.orderservice.response.OrderResponse;
import org.springframework.data.domain.Page;

import java.util.List;

public interface IOrderService {
    OrderResponse placeOrder(PlaceOrderRequest placeOrderRequest);
    List<OrderResponse> getOrdersByUserId(Long userId);
    OrderResponse getOrderDetailsByOrderId(Long orderId);
    OrderResponse updateOrderStatus(Long orderId);
    Page<OrderResponse> getOrdersByPaginationWithUserId(Long userId, int page, int size);
}
