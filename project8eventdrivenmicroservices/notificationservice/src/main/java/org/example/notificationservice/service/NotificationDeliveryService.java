package org.example.notificationservice.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class NotificationDeliveryService {
    private static final Logger log =
            LoggerFactory.getLogger(NotificationDeliveryService.class);

    public boolean sendNotification(String email, String message) {

        log.info("Simulating notification delivery");
        log.info("Recipient: {}", email);
        log.info("Message: {}", message);

        // Temporary simulation, not an actual email delivery.
        return true;
    }
}
