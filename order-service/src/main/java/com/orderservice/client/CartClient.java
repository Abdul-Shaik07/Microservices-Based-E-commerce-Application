package com.orderservice.client;

import com.orderservice.response.CartResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "CART-SERVICE")
public interface CartClient {
    @GetMapping("/cart/api/getCart")
    CartResponse getCart(@RequestHeader("X-User-Id") Long userId);
    @DeleteMapping("/cart/api/clearCart")
    String clearCart(@RequestHeader("X-User-Id") Long userId);
}
