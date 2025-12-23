package com.cart.cartservice.service;

import com.cart.cartservice.client.ProductClient;
import com.cart.cartservice.dto.AddToCartRequest;
import com.cart.cartservice.dto.UpdateQuantityRequest;
import com.cart.cartservice.model.Cart;
import com.cart.cartservice.model.CartItem;
import com.cart.cartservice.repository.CartItemRepository;
import com.cart.cartservice.repository.CartRepository;
import com.cart.cartservice.response.CartItemResponse;
import com.cart.cartservice.response.CartResponse;
import com.cart.cartservice.response.ProductResponse;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CartService implements ICartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductClient productClient;
    private final ModelMapper modelMapper;

    @Override
    public CartResponse addToCart(AddToCartRequest addToCartRequest) {
        // fetch the product id from product-service using feign client.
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
        recalculateTotal(cartById);
        cartRepository.save(cartById);
        return mapToResponse(cartById);
    }

    @Override
    public CartResponse updateQuantity(UpdateQuantityRequest updateQuantityRequest, Long userId) {
        Cart cart = cartRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User id is not found to update"));
        CartItem cartItems = cart.getCartItems().stream()
                .filter(item -> item.getProductId().equals(updateQuantityRequest.getProductId()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Items not found"));
        cartItems.setQuantity(updateQuantityRequest.getQuantity());
        recalculateTotal(cart);
        cartRepository.save(cart);
        return mapToResponse(cart);
    }

    @Override
    public CartResponse removeItem(Long userId, Long productId) {
        Cart cart = cartRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User id is not found to remove"));
        CartItem cartItems = cart.getCartItems().stream()
                .filter(item -> item.getProductId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Items not found"));
        cart.getCartItems().remove(cartItems);
        recalculateTotal(cart);
        cartRepository.save(cart);
        return mapToResponse(cart);
    }

    @Override
    public CartResponse getCart(Long userId) {
        Cart cart = cartRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("user id is not found"));
        return mapToResponse(cart);
    }

    @Override
    public String clearCart(Long userId) {
        // find the cart for the user
        Cart cart = cartRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("user id is not found"));
        // clear the cart
        cart.getCartItems().clear();
        // set the cart price to 0
        cart.setTotalPrice(0.0);
        // save the cart
        cartRepository.save(cart);
        return "Cart cleared successfully";
    }

    private void recalculateTotal(Cart cart) {
        double sum = cart.getCartItems().stream()
                .mapToDouble(i -> i.getPrice() * i.getQuantity())
                .sum();
        cart.setTotalPrice(sum);
    }

    public CartResponse mapToResponse(Cart cart) {
        CartResponse cartResponse = modelMapper.map(cart, CartResponse.class);
        List<CartItemResponse> cartItemResponse = cart.getCartItems().stream()
                .map(item -> modelMapper.map(item, CartItemResponse.class))
                .toList();
        cartResponse.setCartItemResponse(cartItemResponse);
        return cartResponse;
    }
}
