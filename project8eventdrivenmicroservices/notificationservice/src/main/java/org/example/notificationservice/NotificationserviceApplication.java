package org.example.notificationservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the notification microservice.
 */
@SpringBootApplication
public class NotificationserviceApplication {

    /**
     * Starts the notification service application.
     *
     * @param args application arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(NotificationserviceApplication.class, args);
    }

}
