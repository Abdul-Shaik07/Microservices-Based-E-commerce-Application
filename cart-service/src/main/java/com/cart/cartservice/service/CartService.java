package com.cart.cartservice.service;

import com.cart.cartservice.client.ProductClient;
import com.cart.cartservice.dto.AddToCartRequest;
import com.cart.cartservice.dto.UpdateQuantityRequest;
import com.cart.cartservice.model.Cart;
import com.cart.cartservice.model.CartItem;
import com.cart.cartservice.repository.CartItemRepository;
import com.cart.cartservice.repository.CartRepository;
import com.cart.cartservice.response.ProductResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CartService implements ICartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductClient productClient;
    @Override
    public Cart addTocart(AddToCartRequest addToCartRequest) {
        //fecth the product id from product-service using feign client.
        ProductResponse productById = productClient.findProductById(addToCartRequest.getProductId());

        // find the cart that it is available or not, if not it's create a new cart with particular user.
        Cart cartById = cartRepository.findById(addToCartRequest.getUserId())
                                        .orElse(new Cart(addToCartRequest.getUserId(), 0.0, new ArrayList<>()));
        // checking the product will be in the cart or not.
        Optional<CartItem> existingProduct = cartById.getCartItems()
                .stream()
                .filter(item -> item.getProductId().equals(addToCartRequest.getProductId()))
                .findFirst();
        // if the same product is available in the cart, it will increase the quantity and if not it creates a new product in the cart.
        if(existingProduct.isPresent()) {
            CartItem cartItem = existingProduct.get();
            cartItem.setQuantity(cartItem.getQuantity() + addToCartRequest.getQuantity());
        } else {
            CartItem newCartItem = new CartItem();
            newCartItem.setProductId(productById.getId());
            newCartItem.setProductName(productById.getProductName());
            newCartItem.setPrice(productById.getPrice());
            newCartItem.setQuantity(addToCartRequest.getQuantity());
            newCartItem.setCart(cartById);
            cartById.getCartItems().add(newCartItem);
        }

        return null;
    }

    @Override
    public Cart updateQuantity(UpdateQuantityRequest updateQuantityRequest) {
        return null;
    }

    @Override
    public Cart removeItem(Long userId, Long productId) {
        return null;
    }

    @Override
    public Cart getCart(Long userId) {
        return null;
    }

    @Override
    public Cart clearCart(Long userId) {
        return null;
    }
}
