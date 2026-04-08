package com.cart.cartservice.service;

import com.cart.cartservice.client.ProductClient;
import com.cart.cartservice.dto.AddToCartRequest;
import com.cart.cartservice.dto.UpdateQuantityRequest;
import com.cart.cartservice.exception.ProductFallBackException;
import com.cart.cartservice.exception.ProductItemsNotFoundException;
import com.cart.cartservice.exception.UserIdNotFoundException;
import com.cart.cartservice.model.Cart;
import com.cart.cartservice.model.CartItem;
import com.cart.cartservice.repository.CartItemRepository;
import com.cart.cartservice.repository.CartRepository;
import com.cart.cartservice.response.CartItemResponse;
import com.cart.cartservice.response.CartResponse;
import com.cart.cartservice.response.ProductResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CartService implements ICartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductClient productClient;
    private final ModelMapper modelMapper;
    private static final Logger log = LoggerFactory.getLogger(CartService.class);

    @Override
    @CircuitBreaker(name = "productService", fallbackMethod = "productFallBack")
    public CartResponse addToCart(AddToCartRequest addToCartRequest, Long userId) {

        log.info("Finding product id from product-service");

        // fetch the product id from product-service using feign client.
        ProductResponse productById = productClient.findProductById(addToCartRequest.getProductId());
        if(productById != null) {
            log.info("Found");
        } else {
            log.error("Not found");
        }

        // find the cart, it is available or not, if not it's create a new cart with particular user.
        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    Cart cart1 = new Cart();
                    cart1.setUserId(userId);
                    cart1.setTotalPrice(0.0);
                    cart1.setCartItems(new ArrayList<>());
                    return cart1;
                });

        // checking the product will be in the cart or not.
        Optional<CartItem> existingProduct = cart.getCartItems()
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
            newCartItem.setDescription(productById.getDescription());
            newCartItem.setCart(cart);
            cart.getCartItems().add(newCartItem);
        }
        reCalculateTotal(cart);
        cartRepository.save(cart);
        return mapToResponse(cart);
    }

    @Override
    public CartResponse updateQuantity(UpdateQuantityRequest updateQuantityRequest, Long userId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new UserIdNotFoundException("User id is not found to update"));
        CartItem cartItems = cart.getCartItems().stream()
                .filter(item -> item.getProductId().equals(updateQuantityRequest.getProductId()))
                .findFirst()
                .orElseThrow(() -> new ProductItemsNotFoundException("Product items not found"));
        if(updateQuantityRequest.getQuantity() <= 0) {
            cart.getCartItems().remove(cartItems);
        } else {
            cartItems.setQuantity(updateQuantityRequest.getQuantity());
        }

        reCalculateTotal(cart);
        cartRepository.save(cart);
        return mapToResponse(cart);
    }

    @Override
    public CartResponse removeItem(Long userId, Long productId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new UserIdNotFoundException("User id is not found to remove"));
        CartItem cartItems = cart.getCartItems().stream()
                .filter(item -> item.getProductId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new ProductItemsNotFoundException("productId not found to delete"));
        cart.getCartItems().remove(cartItems);
        reCalculateTotal(cart);
        cartRepository.save(cart);
        return mapToResponse(cart);
    }

    @Override
    public CartResponse getCart(Long userId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new UserIdNotFoundException("user id is not found"));
        return mapToResponse(cart);
    }

    @Override
    @Transactional
    public String clearCart(Long userId) {
        // find the cart for the user
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new UserIdNotFoundException( "user id is not found"));
        // clear the cart
        cart.getCartItems().clear();
        // set the cart price to 0
        cart.setTotalPrice(0.0);
        // save the cart
        cartRepository.save(cart);
        return "Cart cleared successfully";
    }

    private void reCalculateTotal(Cart cart) {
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

    public CartResponse productFallBack(AddToCartRequest addToCartRequest, Long userId, Exception exception) {
        throw new ProductFallBackException(" <--- Product Service is unavailable, Please try again. --->");
    }
}
