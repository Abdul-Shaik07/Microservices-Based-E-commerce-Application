package com.orderservice.service;

import com.orderservice.client.CartClient;
import com.orderservice.dto.PlaceOrderRequest;
import com.orderservice.model.Order;
import com.orderservice.model.OrderItem;
import com.orderservice.model.OrderStatus;
import com.orderservice.repository.OrderRepository;
import com.orderservice.response.CartItemResponse;
import com.orderservice.response.CartResponse;
import com.orderservice.response.OrderItemResponse;
import com.orderservice.response.OrderResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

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
        order.setTotalPrice(cart.getTotalPrice());
        order.setStatus(OrderStatus.ORDERED);
        order.setCreatedAt(LocalDateTime.now());

        List<OrderItem> orderItem = new ArrayList();

        for(CartItemResponse cartItemResponse : cart.getCartItemResponse()) {
            OrderItem orderItem1 = new OrderItem();
            orderItem1.setProductId(cartItemResponse.getProductId());
            orderItem1.setProductName(cartItemResponse.getProductName());
            orderItem1.setPrice(cartItemResponse.getPrice());
            orderItem1.setQuantity(cartItemResponse.getQuantity());
            orderItem1.setOrder(order);
            orderItem.add(orderItem1);
        }

        order.setOrderItems(orderItem);
        Order save = orderRepository.save(order);
        cartClient.clearCart(cart.getUserId());
        return mapToResponse(save);
    }

    @Override
    public List<OrderResponse> getOrdersByUserId(Long userId) {
        List<Order> ordersByUserId = orderRepository.getOrdersByUserId(userId);

        if(ordersByUserId.isEmpty()) {
            throw new RuntimeException("products doesn't found on the user " + userId);
        }
        return ordersByUserId.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public OrderResponse getOrderDetailsByOrderId(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("No Order details found with order id " + orderId));
        return mapToResponse(order);
    }

    @Override
    public OrderResponse updateOrderStatus(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("No orders found with order id: " + orderId));
        order.setStatus(OrderStatus.CANCELLED);
        Order savedOrder = orderRepository.save(order);
        return mapToResponse(savedOrder);
    }

    @Override
    public Page<OrderResponse> getOrdersByPaginationWithUserId(Long userId, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size);
        Page<Order> ordersByPaginationWithUserId = orderRepository.getOrdersByPaginationWithUserId(userId, pageRequest);
        return ordersByPaginationWithUserId.map(this::mapToResponse);
    }

    private OrderResponse mapToResponse(Order order) {
        OrderResponse orderResponse = new OrderResponse();
        orderResponse.setUserId(order.getUserId());
        orderResponse.setTotalPrice(order.getTotalPrice());
        orderResponse.setOrderStatus(order.getStatus());
        orderResponse.setCreatedAt(order.getCreatedAt());

        List<OrderItemResponse> orderItemsResponseList = new ArrayList<>();
        for(OrderItem orderItem : order.getOrderItems()) {
            OrderItemResponse orderItemResponse = new OrderItemResponse();
            orderItemResponse.setProductId(orderItem.getProductId());
            orderItemResponse.setProductName(orderItem.getProductName());
            orderItemResponse.setPrice(orderItem.getPrice());
            orderItemResponse.setQuantity(orderItem.getQuantity());
            orderItemsResponseList.add(orderItemResponse);
        }
        orderResponse.setOrderItemResponse(orderItemsResponseList);
        return orderResponse;
    }
}
