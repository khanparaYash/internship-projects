package org.example.notificationservice.util;

import org.springframework.stereotype.Component;

/**
 * Builds customer-facing messages for order events.
 */
@Component
public class NotificationMessageBuilder {

    /**
     * Builds a notification message for an order event type.
     *
     * @param eventType supported order event type
     * @param orderId identifier of the related order
     * @return formatted notification message
     * @throws IllegalArgumentException if the event type is unsupported
     */
    public String buildMessage(String eventType, Long orderId) {

        return switch (eventType) {

            case "CREATED" ->
                    "Your order " + orderId + " has been created.";

            case "PAID" ->
                    "Payment received for order " + orderId + ".";

            case "SHIPPED" ->
                    "Your order " + orderId + " has been shipped.";

            case "DELIVERED" ->
                    "Your order " + orderId + " has been delivered.";

            case "CANCELLED" ->
                    "Your order " + orderId + " has been cancelled.";

            default ->
                    throw new IllegalArgumentException(
                            "Unsupported event type: " + eventType
                    );
        };
    }
}