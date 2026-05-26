package com.inventoryservice.service;

import com.inventoryservice.model.Inventory;
import com.inventoryservice.request.InventoryRequest;
import com.inventoryservice.response.InventoryResponse;
import com.orderservice.event.OrderPlacedEvent;
import com.productservice.event.ProductEvent;

import java.util.List;

public interface IInventoryService {

    void reduceStock(OrderPlacedEvent orderPlacedEvent);
    // InventoryResponse checkStock(Long productId, Integer quantity);
    void createInventory(List<Inventory> inventoryList);
    List<InventoryResponse> getStockByProduct(Long productId);
}
