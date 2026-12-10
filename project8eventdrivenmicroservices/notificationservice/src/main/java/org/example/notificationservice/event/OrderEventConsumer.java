package org.example.notificationservice.event;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.example.notificationservice.entity.Notification;
import org.example.notificationservice.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
public class OrderEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderEventConsumer.class);

    private final ObjectMapper objectMapper;
    private final NotificationService notificationService;

    public OrderEventConsumer(ObjectMapper objectMapper, NotificationService notificationService) {
        this.objectMapper = objectMapper;
        this.notificationService = notificationService;
    }

    @RetryableTopic(
            attempts = "3",
            backOff = @BackOff(delay = 5000)
    )
    @KafkaListener(topics = "order-event")
    public void consume(ConsumerRecord<String, String> record) throws JsonProcessingException {
        OrderCreatedEvent event = objectMapper.readValue(record.value(), OrderCreatedEvent.class);
        log.info("eventType {}, eventId {}, corrId {}",event.status(),event.eventId(),event.correlationId());
        notificationService.processNotification(event);

    }
    @DltHandler
    public void dlt(ConsumerRecord<String, String> record) throws JsonProcessingException {
        OrderCreatedEvent event =
                objectMapper.readValue(record.value(),
                        OrderCreatedEvent.class);
        notificationService.saveFailedNotification(event);
        log.error("Notification Failed -> eventType {}, eventId {}, corrId {}",event.status(),event.eventId(),event.correlationId());
    }
}