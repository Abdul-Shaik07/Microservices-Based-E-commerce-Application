package com.orderservice.service;

import com.orderservice.client.CartClient;
import com.orderservice.client.InventoryClient;
import com.orderservice.dto.OrderStatusRequest;
import com.orderservice.event.OrderItemEvent;
import com.orderservice.event.OrderPlacedEvent;
import com.orderservice.exception.CartFallBackException;
import com.orderservice.exception.ProductOutOfStockException;
import com.orderservice.model.Order;
import com.orderservice.model.OrderItem;
import com.orderservice.model.OrderStatus;
import com.orderservice.repository.OrderRepository;
import com.orderservice.response.*;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService implements IOrderService {
    private final OrderRepository orderRepository;
    private final CartClient cartClient;
    private final ModelMapper modelMapper;
    private final KafkaTemplate<String, OrderPlacedEvent> kafkaTemplate;
    private final InventoryClient inventoryClient;

    @Override
    @CircuitBreaker(name = "cartService", fallbackMethod = "cartFallBack")
    public String placeOrder(Long userId, String email, String username) {

        CartResponse cart = cartClient.getCart(userId);
        if(cart.getCartItemResponse() == null || cart.getCartItemResponse().isEmpty()) {
            throw new RuntimeException("item doesn't present");
        }

        // VALIDATE STOCK
        for(CartItemResponse cartItemResponse : cart.getCartItemResponse()) {
            InventoryResponse inventoryResponse = inventoryClient
                    .checkStock(cartItemResponse.getProductId(), cartItemResponse.getQuantity());
            if(!inventoryResponse.isInStock()) {
                throw new ProductOutOfStockException("Product out of stock: " +cartItemResponse.getProductName());
            }
        }

        // CREATE ORDER IF VALIDATION PASSES
        Order order = new Order();
        order.setUserId(userId);
        order.setTotalPrice(cart.getTotalPrice());
        order.setStatus(OrderStatus.ORDERED);
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());

        List<OrderItem> orderItem = new ArrayList<>();
        for(CartItemResponse cartItemResponse : cart.getCartItemResponse()) {
            OrderItem orderItem1 = new OrderItem();
            orderItem1.setProductId(cartItemResponse.getProductId());
            orderItem1.setProductName(cartItemResponse.getProductName());
            orderItem1.setDescription(cartItemResponse.getDescription());
            orderItem1.setPrice(cartItemResponse.getPrice());
            orderItem1.setQuantity(cartItemResponse.getQuantity());
            orderItem1.setOrder(order);
            orderItem.add(orderItem1);
        }
        order.setOrderItems(orderItem);
        Order saveOrder = orderRepository.save(order);

//        cartClient.clearCart(userId);
        publishOrderEvent(saveOrder, email, username);
        return "Order Placed Successfully";
    }

    @Override
    public List<OrderResponse> getOrdersByUserId(Long userId) {
        Optional<Order> byUserId = orderRepository.findByUserId(userId);

        if(byUserId.isEmpty()) {
            throw new RuntimeException("products doesn't found on the user " + userId);
        }
        return byUserId.stream()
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
    public OrderResponse cancelOrder(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("No orders found with order id: " + orderId));
        if(!order.getUserId().equals(userId)) {
            throw new RuntimeException("unauthorized");
        }
        if (order.getStatus() == OrderStatus.DELIVERED) {
            throw new RuntimeException("Cannot cancel delivered order");
        }
        order.setStatus(OrderStatus.CANCELLED);
        Order savedOrder = orderRepository.save(order);
        return mapToResponse(savedOrder);
    }

//    @Ovecrride
//    public Page<OrderResponse> getOrdersByPaginationWithUserId(Long userId, int page, int size) {
//        PageRequest pageRequest = PageRequest.of(page, size);
//        Page<Order> ordersByPaginationWithUserId = orderRepository.findByUserId(userId, pageRequest);
//        return ordersByPaginationWithUserId.map(this::mapToResponse);
//    }

    private OrderResponse mapToResponse(Order order) {

        OrderResponse orderResponse = modelMapper.map(order, OrderResponse.class);
        orderResponse.setOrderId(order.getOrderId());
        List<OrderItemResponse> orderItemsResponseList = order.getOrderItems().stream()
                .map(item -> modelMapper.map(item, OrderItemResponse.class))
                .toList();

//        OrderResponse orderResponse = new OrderResponse();
//        orderResponse.setUserId(order.getUserId());
//        orderResponse.setTotalPrice(order.getTotalPrice());
//        orderResponse.setOrderStatus(order.getStatus());
//        orderResponse.setCreatedAt(order.getCreatedAt());
//        orderResponse.setUpdatedAt(order.getUpdatedAt());
//
//
//
//        List<OrderItemResponse> orderItemsResponseList = new ArrayList<>();
//        for(OrderItem orderItem : order.getOrderItems()) {
//            OrderItemResponse orderItemResponse = new OrderItemResponse();
//            orderItemResponse.setProductId(orderItem.getProductId());
//            orderItemResponse.setProductName(orderItem.getProductName());
//            orderItemResponse.setDescription(orderItem.getDescription());
//            orderItemResponse.setPrice(orderItem.getPrice());
//            orderItemResponse.setQuantity(orderItem.getQuantity());
//            orderItemsResponseList.add(orderItemResponse);
//        }

        orderResponse.setOrderItemResponse(orderItemsResponseList);
        return orderResponse;
    }

    public OrderResponse cartFallBack(Long userId, Exception exception) {
//        System.out.println("Cart service is down, fallback triggered");
        throw new CartFallBackException("Cart service unavailable. Try again later.");
    }

    public void publishOrderEvent(Order order, String email, String username) {

        List<OrderItemEvent> orderItemEvents = order.getOrderItems().stream()
                .map(item -> new OrderItemEvent(item.getProductId(), item.getProductName(), item.getDescription(), item.getPrice(), item.getQuantity())).toList();

        OrderPlacedEvent orderPlacedEvent = new OrderPlacedEvent(order.getOrderId(),
                order.getUserId(), order.getTotalPrice(), order.getCreatedAt(), email, username, orderItemEvents);
        log.info("Publishing order event: {}", orderPlacedEvent);
        kafkaTemplate.send("order-success-v1", orderPlacedEvent);
    }
}
