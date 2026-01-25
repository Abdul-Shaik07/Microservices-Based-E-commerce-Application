package com.cart.cartservice.controller;

import com.cart.cartservice.dto.AddToCartRequest;
import com.cart.cartservice.dto.UpdateQuantityRequest;
import com.cart.cartservice.response.CartResponse;
import com.cart.cartservice.service.ICartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cart/api")
@RequiredArgsConstructor
public class CartController {

    private final ICartService iCartService;

    @PostMapping("/addToCart")
    public ResponseEntity<CartResponse> addToCart(@RequestBody AddToCartRequest addToCartRequest, @RequestHeader("X-USER-ID") Long userId) {
        return ResponseEntity.ok(iCartService.addToCart(addToCartRequest, userId));
    }
    @PutMapping("/updateQuantity/{userId}")
    public ResponseEntity<CartResponse> updateQuantity(@RequestBody UpdateQuantityRequest updateQuantityRequest, @RequestHeader("X-USER-ID") Long userId) {
        return ResponseEntity.ok(iCartService.updateQuantity(updateQuantityRequest, userId));
    }
    @DeleteMapping("/{userId}/removeItem/{productId}")
    public ResponseEntity<CartResponse> removeItem(@PathVariable Long userId, @PathVariable Long productId) {
        return ResponseEntity.ok(iCartService.removeItem(userId, productId));
    }
    @GetMapping("/getCart/{userId}")
    public ResponseEntity<CartResponse> getCart(@PathVariable Long userId) {
        return ResponseEntity.ok(iCartService.getCart(userId));
    }
    @DeleteMapping("/clearCart/{userId}")
    public ResponseEntity<String> clearCart(@PathVariable Long userId) {
        return ResponseEntity.ok(iCartService.clearCart(userId));
    }
}
