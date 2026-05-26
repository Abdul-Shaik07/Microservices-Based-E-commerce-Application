package com.notification.notification_service.service;

import com.notification.notification_service.enums.MessageStatus;
import com.notification.notification_service.model.Notification;
import com.notification.notification_service.repository.NotificationRepository;
import com.orderservice.event.OrderPlacedEvent;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

@Slf4j
@RequiredArgsConstructor
@Service
public class NotificationService implements INotificationService {

    private final NotificationRepository notificationRepository;
    private final SpringTemplateEngine springTemplateEngine;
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
            Context context = new Context();
            context.setVariable("username", orderPlacedEvent.getUsername());
            context.setVariable("orderId", orderPlacedEvent.getOrderId());
            context.setVariable("amount", orderPlacedEvent.getTotalAmount());
            context.setVariable("date", orderPlacedEvent.getCreatedAt());
            context.setVariable("items", orderPlacedEvent.getOrderItemEvents());
            context.setVariable("address", orderPlacedEvent.getDeliveryAddressEvent());
            String htmlContent = springTemplateEngine.process("order-confirmation", context);
            MimeMessage mimeMessage = javaMailSender.createMimeMessage();
            MimeMessageHelper mimeMessageHelper = new MimeMessageHelper(mimeMessage, true);
            mimeMessageHelper.setTo(orderPlacedEvent.getEmail());
            mimeMessageHelper.setSubject("✅ ORDER CONFIRMATION");
            mimeMessageHelper.setText(htmlContent, true);
            /* SimpleMailMessage simpleMailMessage = new SimpleMailMessage();
            simpleMailMessage.setTo(orderPlacedEvent.getEmail());
            simpleMailMessage.setCc("sa.abbu3@gmail.com");
            simpleMailMessage.setSubject("✅ ORDER CONFIRMATION");
            simpleMailMessage.setText(message);*/
            log.info("📩 Sending notification to user {}: {}", orderPlacedEvent.getUserId(), message);
            javaMailSender.send(mimeMessage);
            notification.setStatus(MessageStatus.SENT);
            log.info("✅ Email sent successfully");
        } catch (Exception e) {
            notification.setStatus(MessageStatus.FAILED);
            log.error("❌ Error processing notification for order {}", orderPlacedEvent.getOrderId(), e);
        }
        notificationRepository.save(notification);
    }
}
