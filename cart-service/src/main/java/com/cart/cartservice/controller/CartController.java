package com.cart.cartservice.controller;

import com.cart.cartservice.dto.AddToCartRequest;
import com.cart.cartservice.dto.UpdateQuantityRequest;
import com.cart.cartservice.response.CartResponse;
import com.cart.cartservice.service.ICartService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.neo4j.Neo4jProperties;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cart/api")
@RequiredArgsConstructor
public class CartController {

    private final ICartService iCartService;

    @PostMapping("/addToCart")
    public ResponseEntity<CartResponse> addToCart(@RequestBody AddToCartRequest addToCartRequest, HttpServletRequest httpServletRequest) {
        Long userId = Long.parseLong(httpServletRequest.getHeader("X-User-Id"));
        return ResponseEntity.ok(iCartService.addToCart(addToCartRequest, userId));
    }
    @PutMapping("/updateQuantity")
    public ResponseEntity<CartResponse> updateQuantity(@RequestBody UpdateQuantityRequest updateQuantityRequest,
                                                       HttpServletRequest httpServletRequest) {
        long userId = Long.parseLong(httpServletRequest.getHeader("X-User-Id"));
        return ResponseEntity.ok(iCartService.updateQuantity(updateQuantityRequest, userId));
    }
    @DeleteMapping("/removeItem/{productId}/{size}")
    public ResponseEntity<CartResponse> removeItem(HttpServletRequest httpServletRequest,
                                                   @PathVariable Long productId,
                                                   @PathVariable String size) {
        Long userId = Long.parseLong(httpServletRequest.getHeader("X-User-Id"));
        return ResponseEntity.ok(iCartService.removeItem(userId, productId, size));
    }
    @GetMapping("/getCart")
    public ResponseEntity<CartResponse> getCart(HttpServletRequest httpServletRequest) {
        Long userId = Long.parseLong(httpServletRequest.getHeader("X-User-Id"));
        return ResponseEntity.ok(iCartService.getCart(userId));
    }
    @DeleteMapping("/clearCart")
    public ResponseEntity<String> clearCart(HttpServletRequest httpServletRequest) {
        Long userId = Long.parseLong(httpServletRequest.getHeader("X-User-Id"));
        return ResponseEntity.ok(iCartService.clearCart(userId));
    }
}
