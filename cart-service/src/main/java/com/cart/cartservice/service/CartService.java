package com.cart.cartservice.service;

import com.cart.cartservice.client.InventoryClient;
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
import com.cart.cartservice.response.InventoryResponse;
import com.cart.cartservice.response.ProductResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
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
    private final InventoryClient inventoryClient;
    private final ModelMapper modelMapper;
    private static final Logger log = LoggerFactory.getLogger(CartService.class);

    @Override
    @Retry(name="productService")
    @CircuitBreaker(name = "productService", fallbackMethod = "productFallBack")
    public CartResponse addToCart(AddToCartRequest addToCartRequest, Long userId) {


        log.info("Finding product id from product-service");

        // fetch the product id from product-service using feign client.
        // ProductResponse productById = productClient.findProductById(addToCartRequest.getProductId());
        ProductResponse productById = getProductById(addToCartRequest);

        if (productById == null) {
            throw new RuntimeException("Product not found");
        }

        log.info("Product Response: {}", productById);

        // ✅ Step 2: Fetch inventory
//        List<InventoryResponse> stockByProduct =
//                inventoryClient.getStockByProduct(addToCartRequest.getProductId());

        List<InventoryResponse> stockByProduct = getStockByProduct(addToCartRequest);

        log.info("Requested size: {}", addToCartRequest.getSize());
        log.info("Available inventory: {}", stockByProduct);


        // ✅ Step 3: Find matching size safely
        InventoryResponse inventoryResponse = stockByProduct.stream()
                .filter(s -> s.getSize() != null &&
                        s.getSize().trim().equalsIgnoreCase(addToCartRequest.getSize().trim()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException(
                        "Size '" + addToCartRequest.getSize() + "' not available. Available: " + stockByProduct
                ));

        log.info("Matched inventory size: {}", inventoryResponse.getSize());


        if (inventoryResponse.getStock() < addToCartRequest.getQuantity()) {
            throw new RuntimeException("Not enough stock");
        }

        // find the cart, it is available or not, if not it's create a new cart with particular user.
        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUserId(userId);
                    newCart.setTotalPrice(0.0);
                    newCart.setCartItems(new ArrayList<>());
                    return cartRepository.save(newCart);
                });

        // checking the product will be in the cart or not.
        Optional<CartItem> existingProduct = cart.getCartItems()
                .stream()
                .filter(item -> item.getProductId().equals(addToCartRequest.getProductId()) &&
                        item.getSize().equals(addToCartRequest.getSize()))
                .findFirst();

        // if the same product is available in the cart, it will increase the quantity and if not it creates a new product in the cart.
        if(existingProduct.isPresent()) {
            CartItem cartItem = existingProduct.get();
            int newQuantity = cartItem.getQuantity() + addToCartRequest.getQuantity();
            if(newQuantity > inventoryResponse.getStock()) {
                log.error("Quantity exceeds more than stock");
                throw new RuntimeException("Exceeds available stock");
            }
            cartItem.setQuantity(newQuantity);
        } else {
            CartItem newCartItem = new CartItem();
            newCartItem.setProductId(productById.getId());
            newCartItem.setProductName(productById.getProductName());
            newCartItem.setPrice(productById.getPrice());
            newCartItem.setQuantity(addToCartRequest.getQuantity());
            newCartItem.setDescription(productById.getDescription());
            newCartItem.setSize(addToCartRequest.getSize());
            newCartItem.setCart(cart);
            cart.getCartItems().add(newCartItem);
        }
        reCalculateTotal(cart);
        cartRepository.save(cart);
        return mapToResponse(cart);
    }

    @CircuitBreaker(name = "productService", fallbackMethod = "productFallBack")
    @Retry(name = "productService")
    public ProductResponse getProductById(AddToCartRequest addToCartRequest) {
        return productClient.findProductById(addToCartRequest.getProductId());
    }

    @CircuitBreaker(name = "inventoryService", fallbackMethod = "inventoryFallBack")
    @Retry(name = "inventoryService")
    public List<InventoryResponse> getStockByProduct(AddToCartRequest addToCartRequest) {
        return inventoryClient.getStockByProduct(addToCartRequest.getProductId());
    }

    @Override
    public CartResponse updateQuantity(UpdateQuantityRequest updateQuantityRequest, Long userId) {
        log.info("USER-ID: {}", userId);
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new UserIdNotFoundException("User id is not found to update"));

        log.info("CART-DETAILS: {}", cart);
        CartItem cartItems = cart.getCartItems().stream()
                .filter(item -> item.getProductId().equals(updateQuantityRequest.getProductId()) &&
                        item.getSize().equals(updateQuantityRequest.getSize()))
                .findFirst()
                .orElseThrow(() -> new ProductItemsNotFoundException("Product items not found"));
        if(updateQuantityRequest.getQuantity() <= 0) {
            cart.getCartItems().remove(cartItems);
        } else {
            // 🔥 Validate stock
            InventoryResponse inventoryResponse = inventoryClient
                    .getStockByProduct(updateQuantityRequest.getProductId())
                    .stream()
                    .filter(s -> s.getSize().equals(updateQuantityRequest.getSize()))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Size not available"));

            if (updateQuantityRequest.getQuantity() > inventoryResponse.getStock()) {
                throw new RuntimeException("Quantity Exceeds more than stock");
            }
            cartItems.setQuantity(updateQuantityRequest.getQuantity());
        }

        reCalculateTotal(cart);
        cartRepository.save(cart);
        return mapToResponse(cart);
    }


    @Override
    public CartResponse removeItem(Long userId, Long productId, String size) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new UserIdNotFoundException("User id is not found to remove"));

        CartItem cartItems = cart.getCartItems().stream()
                .filter(item -> item.getProductId().equals(productId) && item.getSize().equals(size))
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
//        CartResponse cartResponse = modelMapper.map(cart, CartResponse.class);
//        List<CartItemResponse> cartItemResponse = cart.getCartItems().stream()
//                .map(item -> modelMapper.map(item, CartItemResponse.class))
//                .toList();
        CartResponse cartResponse = new CartResponse();
        cartResponse.setId(cart.getId());
        cartResponse.setUserId(cart.getUserId());
        cartResponse.setTotalPrice(cart.getTotalPrice());
        List<CartItemResponse> items = cart.getCartItems().stream()
                .map(item -> {
                    CartItemResponse cartItemResponse = new CartItemResponse();
                    cartItemResponse.setProductId(item.getProductId());
                    cartItemResponse.setProductName(item.getProductName());
                    cartItemResponse.setDescription(item.getDescription());
                    cartItemResponse.setPrice(item.getPrice());
                    cartItemResponse.setQuantity(item.getQuantity());
                    cartItemResponse.setSize(item.getSize());
                    return cartItemResponse;
                }).toList();
        cartResponse.setCartItemResponse(items);
        return cartResponse;
    }

    public CartResponse productFallBack(AddToCartRequest addToCartRequest, Long userId, Exception exception) {
        log.error("🔥 Actual error in addToCart(): ", exception);
        throw new ProductFallBackException("Cart operation failed: " + exception.getMessage());
    }

    public List<InventoryResponse> inventoryFallBack(AddToCartRequest addToCartRequest, Exception exception) {
        log.error("INVENTORY SERVICE is stopped:", exception);
        throw new InventoryFallBackException("INVENTORY-SERVICE is stopped: ", exception.getMessage());

    }
}
