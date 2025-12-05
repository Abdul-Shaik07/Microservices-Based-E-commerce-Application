package com.cart.cartservice.service;

import com.cart.cartservice.dto.AddToCartRequest;
import com.cart.cartservice.dto.UpdateQuantityRequest;
import com.cart.cartservice.model.Cart;
import com.cart.cartservice.repository.CartRepository;

public interface ICartService {
    Cart addTocart(AddToCartRequest addToCartRequest);
    Cart updateQuantity(UpdateQuantityRequest updateQuantityRequest);
    Cart removeItem(Long userId, Long productId);
    Cart getCart(Long userId);
    Cart clearCart(Long userId);

}
