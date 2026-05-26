package com.cart.cartservice.client;

import com.cart.cartservice.response.ProductResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "PRODUCT-SERVICE")
public interface ProductClient {
    @GetMapping("/products/api/public/getProductById/{id}")
    ProductResponse findProductById(@PathVariable Long id);
}
