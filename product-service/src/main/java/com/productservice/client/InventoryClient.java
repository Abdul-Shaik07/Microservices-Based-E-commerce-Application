package com.productservice.client;

import com.productservice.response.InventoryResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.List;

@FeignClient(name = "INVENTORY-SERVICE")
public interface InventoryClient {

    @GetMapping("/inventory/api/getStockByProduct/{productId}")
    List<InventoryResponse> getStockByProduct(@PathVariable Long productId);
}
