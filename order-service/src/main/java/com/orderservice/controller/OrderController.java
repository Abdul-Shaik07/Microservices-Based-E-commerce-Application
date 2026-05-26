package com.orderservice.controller;
import com.orderservice.dto.OrderStatusRequest;
import com.orderservice.response.OrderResponse;
import com.orderservice.service.IOrderService;
import jakarta.servlet.http.HttpServletRequest;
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
    public ResponseEntity<String> placeOrder(HttpServletRequest httpServletRequest) {
        Long userId = Long.parseLong(httpServletRequest.getHeader("X-User-Id"));
        String email = httpServletRequest.getHeader("X-User-Email");
        String username = httpServletRequest.getHeader("X-User-Name");
        return ResponseEntity.status(200).body(iOrderService.placeOrder(userId, email, username));
    }

    @PatchMapping("/cancelOrder/{orderId}")
    public ResponseEntity<OrderResponse> cancelOrder(@PathVariable Long orderId, HttpServletRequest httpServletRequest) {
        Long userId = Long.parseLong(httpServletRequest.getHeader("X-User-Id"));
        return ResponseEntity.status(200).body(iOrderService.cancelOrder(orderId, userId));
    }

    @GetMapping("/getOrdersByUserId")
    public ResponseEntity<List<OrderResponse>> getOrdersByUserId(HttpServletRequest httpServletRequest) {
        Long userId = Long.parseLong(httpServletRequest.getHeader("X-User-Id"));
        return ResponseEntity.status(200).body(iOrderService.getOrdersByUserId(userId));
    }

    @GetMapping("/getOrderDetailsByOrderId/{orderId}")
    public ResponseEntity<OrderResponse> getOrderDetailsByOrderId(@PathVariable Long orderId) {
        return ResponseEntity.status(200).body(iOrderService.getOrderDetailsByOrderId(orderId));
    }

    @GetMapping("/getOrdersByPaginationWithUserId")
    public ResponseEntity<Page<OrderResponse>> getOrdersByPaginationWithUserId(@RequestParam(defaultValue = "0") int page,
                                                                               @RequestParam(defaultValue = "5") int size,
                                                                               HttpServletRequest httpServletRequest) {
        Long userId = Long.parseLong(httpServletRequest.getHeader("X-User-Id"));
        return ResponseEntity.ok(iOrderService.getOrdersByPaginationWithUserId(userId, page, size));
    }
}
