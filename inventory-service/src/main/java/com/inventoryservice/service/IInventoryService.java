package com.inventoryservice.service;

import com.inventoryservice.response.InventoryResponse;
import com.orderservice.event.OrderPlacedEvent;
import com.productservice.event.ProductEvent;

public interface IInventoryService {

    void reduceStock(OrderPlacedEvent orderPlacedEvent);
    InventoryResponse checkStock(Long productId, Integer quantity);
}
