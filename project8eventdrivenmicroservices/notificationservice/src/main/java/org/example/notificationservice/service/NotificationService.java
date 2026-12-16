package org.example.notificationservice.service;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.example.notificationservice.entity.Notification;
import org.example.notificationservice.entity.NotificationStatus;
import org.example.notificationservice.event.OrderCreatedEvent;
import org.example.notificationservice.repository.NotificationRepository;
import org.example.notificationservice.util.NotificationMessageBuilder;
import org.springframework.stereotype.Service;

/**
 * Processes order events and persists the resulting notification status.
 */
@Slf4j
@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationMessageBuilder messageBuilder;
    private final NotificationDeliveryService deliveryService;

    /**
     * Creates a notification service.
     *
     * @param notificationRepository repository used to persist and check notifications
     * @param messageBuilder builder used to create notification messages
     * @param deliveryService service used to deliver notifications
     */
    public NotificationService(NotificationRepository notificationRepository, NotificationMessageBuilder messageBuilder, NotificationDeliveryService deliveryService) {

        this.notificationRepository = notificationRepository;
        this.messageBuilder = messageBuilder;
        this.deliveryService = deliveryService;
    }

    /**
     * Processes an order event by delivering a notification and recording it as sent.
     * Duplicate events are ignored based on their event identifier.
     *
     * @param event order event to process
     * @throws RuntimeException when notification delivery fails
     */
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

    /**
     * Persists a failed notification for an order event.
     * Duplicate events are ignored based on their event identifier.
     *
     * @param event order event that could not be delivered
     */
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