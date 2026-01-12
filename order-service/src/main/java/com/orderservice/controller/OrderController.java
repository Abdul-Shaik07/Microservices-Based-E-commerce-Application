package com.orderservice.controller;

import com.orderservice.dto.PlaceOrderRequest;
import com.orderservice.response.OrderResponse;
import com.orderservice.service.IOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/order/api")
@RequiredArgsConstructor
public class OrderController {
    private final IOrderService iOrderService;

    @PostMapping("/placeOrder")
    public ResponseEntity<OrderResponse> placeOrder(@RequestBody PlaceOrderRequest placeOrderRequest) {
        return ResponseEntity.ok(iOrderService.placeOrder(placeOrderRequest));
    }

    @PutMapping("/updateOrder/{orderId}")
    public ResponseEntity<OrderResponse> updateOrderStatus(@PathVariable Long orderId) {
        return ResponseEntity.ok(iOrderService.updateOrderStatus(orderId));
    }

    @GetMapping("/getOrdersByUserId/{userId}")
    public ResponseEntity<List<OrderResponse>> getOrdersByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(iOrderService.getOrdersByUserId(userId));
    }

    @GetMapping("/getOrderDetailsByOrderId/{orderId}")
    public ResponseEntity<OrderResponse> getOrderDetailsByOrderId(Long orderId) {
        return ResponseEntity.ok(iOrderService.getOrderDetailsByOrderId(orderId));
    }

    @GetMapping("/getOrdersByPaginationWithUserId/{userId}")
    public ResponseEntity<Page<OrderResponse>> getOrdersByPaginationWithUserId(@PathVariable Long userId,
                                                                               @RequestParam(defaultValue = "0") int page,
                                                                               @RequestParam(defaultValue = "5") int size) {
        return ResponseEntity.ok(iOrderService.getOrdersByPaginationWithUserId(userId, page, size));
    }




}
