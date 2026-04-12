package com.inventoryservice.consumer;

import com.inventoryservice.model.Inventory;
import com.inventoryservice.repository.InventoryRepository;
import com.inventoryservice.service.IInventoryService;
import com.productservice.event.ProductEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Slf4j
@Service
public class InventoryProductConsumer {

//    private final IInventoryService iInventoryService;

    private final InventoryRepository inventoryRepository;

    @KafkaListener(topics = "product-topic-v1", groupId = "inventory-group")
    public void consume(ProductEvent productEvent) {

        log.info("Received product event: {}", productEvent);

        Inventory inventory = new Inventory();
        inventory.setProductId(productEvent.getProductId());
        inventory.setStock(Math.toIntExact(productEvent.getStock()));
        inventoryRepository.save(inventory);

        log.info("✅ Inventory created for productId: {}", productEvent.getProductId());

    }
}
