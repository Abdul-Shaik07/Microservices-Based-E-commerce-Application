package com.orderservice.client;

import com.orderservice.response.InventoryResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "INVENTORY-SERVICE")
public interface InventoryClient {

    @GetMapping("/inventory/api/checkStock")
    InventoryResponse checkStock(@RequestParam Long productId,
                                 @RequestParam Integer quantity);

    @GetMapping("/inventory/api/getStockByProduct/{productId}")
    List<InventoryResponse> getStockByProduct(@PathVariable Long productId);


}
