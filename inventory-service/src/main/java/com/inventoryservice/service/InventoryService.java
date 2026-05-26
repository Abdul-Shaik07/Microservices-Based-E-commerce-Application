package com.inventoryservice.service;

import com.inventoryservice.model.Inventory;
import com.inventoryservice.repository.InventoryRepository;
import com.inventoryservice.response.InventoryResponse;
import com.orderservice.event.OrderItemEvent;
import com.orderservice.event.OrderPlacedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService implements IInventoryService{

    private final InventoryRepository inventoryRepository;
    private final ModelMapper modelMapper;

    @Transactional
    public void reduceStock(OrderPlacedEvent orderPlacedEvent) {

        List<OrderItemEvent> orderItemEvents = orderPlacedEvent.getOrderItemEvents();
        List<Inventory> updatedItems = new ArrayList<>();

        for(OrderItemEvent item: orderItemEvents) {
            Long productId = item.getProductId();
            String size = item.getSize();
            Integer quantity = item.getQuantity();
            Inventory inventory = inventoryRepository.findByProductIdAndSize(productId, size)
                    .orElseThrow(() -> new RuntimeException("Inventory not found for productId: " + productId + "Size: " +size));
            if(inventory.getAvailableQuantity() < quantity) {
                log.info("Insufficient stock: {} {}", item.getProductId(), item.getProductName());
            }
            inventory.setAvailableQuantity(inventory.getAvailableQuantity() - item.getQuantity());
            updatedItems.add(inventory);
            log.info("Stock reduced for product {} → remaining {}",
                    productId, inventory.getAvailableQuantity(), item.getSize());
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
    @Transactional
    public void createInventory(List<Inventory> inventoryList) {
        inventoryRepository.saveAll(inventoryList);
    }

    @Override
    public List<InventoryResponse> getStockByProduct(Long productId) {
        List<Inventory> inventory = inventoryRepository.findByProductId(productId);
        if(inventory.isEmpty()) {
            throw new RuntimeException("inventory is empty");
        }
        return inventory.stream().map(this::mapToResponse).toList();
    }

    private InventoryResponse mapToResponse(Inventory inventory) {
        InventoryResponse inventoryResponse = new InventoryResponse();
        inventoryResponse.setSize(inventory.getSize());
        inventoryResponse.setStock(inventory.getAvailableQuantity());
        return inventoryResponse;
    }
//    @Override
//    public InventoryResponse checkStock(Long productId, Integer quantity) {
//        Inventory inventory = inventoryRepository.findByProductId(productId)
//                .orElseThrow(() -> new RuntimeException("Product not found"));
//        if(inventory.getStock() >= quantity) {
//            return new InventoryResponse(true);
//        } else {
//            return new InventoryResponse(false);
//        }
//    }
}
