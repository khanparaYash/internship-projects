package org.example.orderservice.event;


import java.time.LocalDateTime;

/**
 * Kafka event describing an order lifecycle change.
 *
 * @param eventId unique event identifier
 * @param eventType event source type
 * @param timestamp event creation time
 * @param correlationId request correlation identifier
 * @param orderId affected order identifier
 * @param status current order status
 * @param customerEmail customer email address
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