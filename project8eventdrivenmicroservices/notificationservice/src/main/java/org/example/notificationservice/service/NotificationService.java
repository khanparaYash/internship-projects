package org.example.notificationservice.service;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.example.notificationservice.entity.Notification;
import org.example.notificationservice.entity.NotificationStatus;
import org.example.notificationservice.event.OrderCreatedEvent;
import org.example.notificationservice.repository.NotificationRepository;
import org.example.notificationservice.util.NotificationMessageBuilder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationMessageBuilder messageBuilder;
    private final NotificationDeliveryService deliveryService;

    public NotificationService(NotificationRepository notificationRepository, NotificationMessageBuilder messageBuilder, NotificationDeliveryService deliveryService) {

        this.notificationRepository = notificationRepository;
        this.messageBuilder = messageBuilder;
        this.deliveryService = deliveryService;
    }

    @Transactional
    public void processNotification(OrderCreatedEvent event) {
        // Prevent duplicate event processing
        if (notificationRepository.existsByEventId(event.eventId())) {
            return;
        }

        String message = messageBuilder.buildMessage(event.status(), event.orderId());
        boolean sent = deliveryService.sendNotification(event.customerEmail(), message);
        if (!sent) {
            throw new RuntimeException("Notification delivery failed");
        }

        Notification notification = new Notification();
        notification.setEventId(event.eventId());
        notification.setOrderId(event.orderId());
        notification.setEventType(event.eventType());
        notification.setCustomerEmail(event.customerEmail());
        notification.setMessage(message);
        notification.setStatus(NotificationStatus.SENT);
        notificationRepository.save(notification);
    }

    public void saveFailedNotification(OrderCreatedEvent event){
        if (notificationRepository.existsByEventId(event.eventId())) {
            return;
        }
        String message = messageBuilder.buildMessage(event.status(), event.orderId());
        Notification notification = new Notification();
        notification.setEventId(event.eventId());
        notification.setOrderId(event.orderId());
        notification.setEventType(event.eventType());
        notification.setCustomerEmail(event.customerEmail());
        notification.setMessage(message);
        notification.setStatus(NotificationStatus.FAILED);
        notificationRepository.save(notification);
    }
}