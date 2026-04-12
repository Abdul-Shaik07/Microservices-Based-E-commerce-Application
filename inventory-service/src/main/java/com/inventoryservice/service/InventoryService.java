package com.inventoryservice.service;

import com.inventoryservice.model.Inventory;
import com.inventoryservice.repository.InventoryRepository;
import com.inventoryservice.response.InventoryResponse;
import com.orderservice.event.OrderItemEvent;
import com.orderservice.event.OrderPlacedEvent;
import com.productservice.event.ProductEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService implements IInventoryService{

    private final InventoryRepository inventoryRepository;

    @Transactional
    public void reduceStock(OrderPlacedEvent orderPlacedEvent) {


        List<OrderItemEvent> orderItemEvents = orderPlacedEvent.getOrderItemEvents();
        List<Inventory> updatedItems = new ArrayList<>();

        for(OrderItemEvent item: orderItemEvents) {
            Long productId = item.getProductId();
            Integer quantity = item.getQuantity();
            Inventory inventory = inventoryRepository.findById(productId)
                    .orElseThrow(() -> new RuntimeException("Inventory not found for productId: " + productId));
            if(inventory.getStock() < quantity) {
                log.info("Insufficient stock: {} {}", item.getProductId(), item.getProductName());
            }
            inventory.setStock(inventory.getStock() - item.getQuantity());
            updatedItems.add(inventory);
            log.info("Stock reduced for product {} → remaining {}",
                    productId, inventory.getStock());
        }

//        Inventory inventory = inventoryRepository.findById()
//                    .orElseThrow(() -> new RuntimeException("Product Id not found"));
//            if(inventory.getStock() < orderItemEvent.getQuantity()) {
//                throw new RuntimeException("stock is less than your quantity, please buy within stock availability");
//            }
//
//            inventory.setStock(inventory.getStock() - orderItemEvent.getQuantity());
//
//            updatedItems.add(inventory);

        inventoryRepository.saveAll(updatedItems);
    }

    @Override
    public InventoryResponse checkStock(Long productId, Integer quantity) {
        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        if(inventory.getStock() >= quantity) {
            return new InventoryResponse(true);
        } else {
            return new InventoryResponse(false);
        }
    }
}
