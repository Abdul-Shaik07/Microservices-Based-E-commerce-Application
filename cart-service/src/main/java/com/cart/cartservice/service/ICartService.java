package com.cart.cartservice.service;

import com.cart.cartservice.dto.AddToCartRequest;
import com.cart.cartservice.dto.UpdateQuantityRequest;
import com.cart.cartservice.model.Cart;
import com.cart.cartservice.repository.CartRepository;
import com.cart.cartservice.response.CartResponse;

public interface ICartService {
    CartResponse addToCart(AddToCartRequest addToCartRequest, Long userId);
    CartResponse updateQuantity(UpdateQuantityRequest updateQuantityRequest, Long userId);
    CartResponse removeItem(Long userId, Long productId, String size);
    CartResponse getCart(Long userId);
    String clearCart(Long userId);

}
