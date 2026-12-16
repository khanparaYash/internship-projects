package org.example.notificationservice.event;


import java.time.LocalDateTime;

/**
 * Immutable event emitted when an order is created or changes status.
 *
 * @param eventId unique event identifier
 * @param eventType event category
 * @param timestamp time when the event was created
 * @param correlationId identifier used to correlate the request and event
 * @param orderId identifier of the related order
 * @param status order status associated with the event
 * @param customerEmail recipient email address
 * @param totalAmount order total amount
 */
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