package org.example.orderservice.event;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.orderservice.entity.Order;
import org.slf4j.MDC;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
/**
 * Serializes and publishes order lifecycle events to Kafka.
 */
public class OrderEventProducer {

    private static final String TOPIC = "order-event";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    /**
     * Creates an event producer for the configured Kafka template and JSON mapper.
     *
     * @param kafkaTemplate Kafka template used to send event messages
     * @param objectMapper JSON serializer for event records
     */
    public OrderEventProducer(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * Publishes the current state of an order as an order-event message.
     *
     * @param order order whose state should be published
     * @throws IllegalStateException if event serialization fails
     */
    public void publishOrderEvent(Order order) {

        try {
            OrderCreatedEvent event = new OrderCreatedEvent(UUID.randomUUID().toString(), "Order-service", LocalDateTime.now(), MDC.get("correlationId"), order.getId(), order.getStatus().name(), order.getCustomerEmail(), order.getTotalAmount());

            String message = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(TOPIC, String.valueOf(event.orderId()), message);

        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize order event", e);
        }
    }
}
