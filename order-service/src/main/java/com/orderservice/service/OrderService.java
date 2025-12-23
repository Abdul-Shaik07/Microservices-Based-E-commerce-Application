package com.orderservice.service;

import com.orderservice.client.CartClient;
import com.orderservice.dto.PlaceOrderRequest;
import com.orderservice.model.Order;
import com.orderservice.model.OrderStatus;
import com.orderservice.repository.OrderRepository;
import com.orderservice.response.CartItemResponse;
import com.orderservice.response.CartResponse;
import com.orderservice.response.OrderResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class OrderService implements IOrderService {
    private final OrderRepository orderRepository;
    private final CartClient cartClient;
    @Override
    public OrderResponse placeOrder(PlaceOrderRequest placeOrderRequest) {

        CartResponse cart = cartClient.getCart(placeOrderRequest.getUserId());
        if(cart.getCartItemResponse() == null || cart.getCartItemResponse().isEmpty()) {
            throw new RuntimeException("item doesn't present");
        }

        Order order = new Order();
        order.setUserId(cart.getUserId());
        order.setTotalAmount(cart.getTotalPrice());
        order.setStatus(OrderStatus.ORDERED);

        Stream<CartItemResponse> stream = cart.getCartItemResponse().stream()
                .map(item -> )


    }
}
