package com.orderservice.client;

import com.orderservice.response.InventoryResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "inventory-service")
public interface InventoryClient {

    @GetMapping("/inventory/api/checkStock")
    InventoryResponse checkStock(@RequestParam Long productId,
                                 @RequestParam Integer quantity);


}
