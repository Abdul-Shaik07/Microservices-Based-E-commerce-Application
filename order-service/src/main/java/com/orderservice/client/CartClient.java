package com.orderservice.client;

import com.orderservice.response.CartResponse;
import jakarta.ws.rs.Path;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "CART-SERVICE")
public interface CartClient {
    @GetMapping("/cart/api/getCart/{userId}")
    CartResponse getCart(@PathVariable Long userId);
    @GetMapping("/cart/api/clearCart/{userId}")
    String clearCart(@PathVariable Long userId);
}
