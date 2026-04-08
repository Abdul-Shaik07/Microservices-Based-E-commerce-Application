package com.notification.notification_service.service;

import com.orderservice.event.OrderPlacedEvent;

public interface INotificationService {

    void sendNotification(OrderPlacedEvent orderPlacedEvent);
}
