package com.inventoryservice.consumer;

import com.inventoryservice.service.InventoryService;
import com.orderservice.event.OrderPlacedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryOrderConsumer {

    private final InventoryService inventoryService;

    @KafkaListener(topics = "order-success-v1", groupId = "inventory-group")
    public void consume(OrderPlacedEvent orderPlacedEvent) {

        log.info("Received order event: {}", orderPlacedEvent);

        try {
            inventoryService.reduceStock(orderPlacedEvent);
        } catch (Exception e) {
            log.error("Stock update failed event: {}", orderPlacedEvent, e);
            throw e;
        }

    }
}
