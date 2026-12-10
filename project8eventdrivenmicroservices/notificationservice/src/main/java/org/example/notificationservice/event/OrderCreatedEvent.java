package org.example.notificationservice.event;


import java.time.LocalDateTime;

public record OrderCreatedEvent(
        String eventId,
        String eventType,
        LocalDateTime timestamp,
        String correlationId,
        Long orderId,
        String status,
        String customerEmail,
        Integer totalAmount
) {
}