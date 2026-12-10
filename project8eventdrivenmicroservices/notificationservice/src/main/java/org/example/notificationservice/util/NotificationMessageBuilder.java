package org.example.notificationservice.util;

import org.springframework.stereotype.Component;

@Component
public class NotificationMessageBuilder {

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