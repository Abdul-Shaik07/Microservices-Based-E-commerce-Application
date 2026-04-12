package com.inventoryservice.controller;

import com.inventoryservice.response.InventoryResponse;
import com.inventoryservice.service.IInventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/inventory/api")
@RequiredArgsConstructor
public class InventoryController {

    private final IInventoryService iInventoryService;

    @GetMapping("/checkStock")
    public ResponseEntity<InventoryResponse> checkStock(@RequestParam("productId") Long productId,
                                                        @RequestParam("quantity") Integer quantity) {
        return ResponseEntity.status(200).body(iInventoryService.checkStock(productId, quantity));
    }
}
