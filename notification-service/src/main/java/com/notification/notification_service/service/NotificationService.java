package com.notification.notification_service.service;

import com.notification.notification_service.enums.MessageStatus;
import com.notification.notification_service.model.Notification;
import com.notification.notification_service.repository.NotificationRepository;
import com.orderservice.event.OrderPlacedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
@Slf4j
@RequiredArgsConstructor
@Service
public class NotificationService implements INotificationService {

    private final NotificationRepository notificationRepository;
    private final JavaMailSender javaMailSender;

    @Override
    public void sendNotification(OrderPlacedEvent orderPlacedEvent) {

        if(notificationRepository.existsByOrderId(orderPlacedEvent.getOrderId())) {
            log.info("Duplicate event detected, skipping email");
            return;
        }

        log.info("Received Order Event: {}", orderPlacedEvent);

        String message = "✅ Order " + orderPlacedEvent.getOrderId() +
                " placed successfully! Amount: ₹" + orderPlacedEvent.getTotalAmount();
        Notification notification = new Notification();
        notification.setOrderId(orderPlacedEvent.getOrderId());
        notification.setUserId(orderPlacedEvent.getUserId());
        notification.setMessage(message);
        notification.setCreatedAt(orderPlacedEvent.getCreatedAt());
        notification.setStatus(MessageStatus.PENDING);
        try {
            notificationRepository.save(notification);
            SimpleMailMessage simpleMailMessage = new SimpleMailMessage();
            simpleMailMessage.setTo(orderPlacedEvent.getEmail());
//            simpleMailMessage.setCc("sa.abbu3@gmail.com");
            simpleMailMessage.setSubject("✅ ORDER CONFIRMATION");
            simpleMailMessage.setText(message);
            log.info("📩 Sending notification to user {}: {}", orderPlacedEvent.getUserId(), message);
            javaMailSender.send(simpleMailMessage);
            notification.setStatus(MessageStatus.SENT);
            log.info("✅ Email sent successfully");

        } catch (Exception e) {
            notification.setStatus(MessageStatus.FAILED);
            log.error("❌ Error processing notification for order {}", orderPlacedEvent.getOrderId(), e);
        }

        notificationRepository.save(notification);
    }
}
