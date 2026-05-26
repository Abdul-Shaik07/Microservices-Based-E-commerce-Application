package com.inventoryservice.controller;

import com.inventoryservice.model.Inventory;
import com.inventoryservice.response.InventoryResponse;
import com.inventoryservice.service.IInventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/inventory/api")
@RequiredArgsConstructor
public class InventoryController {

    private final IInventoryService iInventoryService;

    @PostMapping("/createInventory")
    public ResponseEntity<String> createInventory(@RequestBody List<Inventory> inventoryList) {
        iInventoryService.createInventory(inventoryList);
        return ResponseEntity.status(200).body("inventory created");
    }

    @GetMapping("/getStockByProduct/{productId}")
    public ResponseEntity<List<InventoryResponse>> getStockByProduct(@PathVariable Long productId) {
        return ResponseEntity.status(200).body(iInventoryService.getStockByProduct(productId));
    }



//    @GetMapping("/checkStock")
//    public ResponseEntity<InventoryResponse> checkStock(@RequestParam("productId") Long productId,
//                                                        @RequestParam("quantity") Integer quantity) {
//        return ResponseEntity.status(200).body(iInventoryService.checkStock(productId, quantity));
//    }
}
