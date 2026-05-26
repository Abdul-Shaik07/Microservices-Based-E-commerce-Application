package com.inventoryservice.consumer;

import com.inventoryservice.model.Inventory;
import com.inventoryservice.repository.InventoryRepository;
import com.inventoryservice.service.IInventoryService;
import com.productservice.event.ProductEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Slf4j
@Service
public class InventoryProductConsumer {

//    private final IInventoryService iInventoryService;

    private final InventoryRepository inventoryRepository;

    @KafkaListener(topics = "product-topic-v1", groupId = "inventory-group")
    public void consume(ProductEvent productEvent) {

        try {
            log.info("Received product event: {}", productEvent);
            List<Inventory> inventoryList = productEvent.getSizeStock().stream().map(s -> {
                Inventory inventory = inventoryRepository.findFirstByProductIdAndSize(productEvent.getProductId(), s.getSize()).orElse(new Inventory());
                inventory.setProductId(productEvent.getProductId());
                inventory.setSize(s.getSize());
                inventory.setAvailableQuantity(s.getQuantity());
                return inventory;
            }).toList();

            inventoryRepository.saveAll(inventoryList);
            log.info("✅ Inventory created for productId: {}", productEvent.getProductId());
        } catch (Exception e) {
            log.error("❌ INVENTORY CONSUMER ERROR",e);
        }


    }


}
