package com.notification.notification_service.consumer;

import com.notification.notification_service.service.INotificationService;
import com.orderservice.event.OrderPlacedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class NotificationConsumer {

    private final INotificationService iNotificationService;

    @KafkaListener(topics = "order-success-v1", groupId = "notification-group")
    public void consume(OrderPlacedEvent orderPlacedEvent) {
        log.info("Order Data: {}", orderPlacedEvent);
        iNotificationService.sendNotification(orderPlacedEvent);
    }
}
