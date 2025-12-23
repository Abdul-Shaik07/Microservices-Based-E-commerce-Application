package com.orderservice.service;

import com.orderservice.dto.PlaceOrderRequest;
import com.orderservice.response.OrderResponse;

public interface IOrderService {
    OrderResponse placeOrder(PlaceOrderRequest placeOrderRequest);
}
