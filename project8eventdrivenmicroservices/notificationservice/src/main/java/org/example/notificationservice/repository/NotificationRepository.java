package org.example.notificationservice.repository;


import org.example.notificationservice.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    boolean existsByEventId(String eventId);
}